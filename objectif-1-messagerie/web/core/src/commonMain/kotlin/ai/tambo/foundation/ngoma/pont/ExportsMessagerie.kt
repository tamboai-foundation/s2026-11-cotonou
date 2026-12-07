@file:OptIn(ExperimentalJsExport::class)

package ai.tambo.foundation.ngoma.pont

import ai.tambo.foundation.ngoma.models.Conversation
import ai.tambo.foundation.ngoma.models.Media
import ai.tambo.foundation.ngoma.models.Message
import ai.tambo.foundation.ngoma.models.Participation
import ai.tambo.foundation.ngoma.models.Reaction
import ai.tambo.foundation.ngoma.models.Utilisateur
import ai.tambo.tmodeler.field.operation.*
import ai.tambo.tmodeler.ms.ext.*
import ai.tambo.tmodeler.scheduler.TGate
import ai.tambo.tmodeler.scheduler.TmsScope
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport
import kotlin.js.JsName

/*
 * Groupe B — Module 2 : conversations et messages (MessagingBridge).
 * Règles : seul un participant lit et écrit dans une conversation ; seul l'auteur modifie ou supprime
 * son message ; un message supprimé devient « Message supprimé » (D3) ; une réaction par personne
 * et par message, réagir à nouveau la remplace, le même emoji la retire (D5) ;
 * épingler, sourdine, archiver et « lu » sont propres à chaque participant (Participation).
 */

private class Acces(val moi: Utilisateur, val conversation: Conversation, val participation: Participation)

context(TmsScope)
private fun participationDe(c: Conversation, u: Utilisateur): Participation? {
    val t = Participation.tms.lambda
    return Participation.tms.with(t).lazy().filter((t.conversation eq c) and (t.utilisateur eq u)).build().firstOrNull()
}

context(TmsScope)
private fun participants(c: Conversation): List<Participation> {
    val t = Participation.tms.lambda
    return Participation.tms.with(t).lazy().filter(t.conversation eq c).build()
}

/** Vérifie que je participe à la conversation (sinon refus). */
context(TmsScope)
private fun acces(conversationId: Double): Acces {
    val u = moi()
    val c = trouver(Conversation.tms, conversationId) ?: refuse("CONVERSATION_INCONNUE")
    val p = participationDe(c, u) ?: refuse("PAS_PARTICIPANT")
    return Acces(u, c, p)
}

/** Un message dont je suis l'auteur (sinon refus). */
context(TmsScope)
private fun monMessage(messageId: Double): Message {
    val u = moi()
    val m = trouver(Message.tms, messageId) ?: refuse("MESSAGE_INCONNU")
    if (!m.auteur.available() || m.auteur_._id_ != u._id_) refuse("PAS_AUTEUR")
    if (m.supprime_) refuse("MESSAGE_SUPPRIME")
    return m
}

/** Titre affiché : celui du groupe, ou le nom de l'autre personne pour une discussion à deux. */
context(TmsScope)
private fun titreAffiche(c: Conversation, u: Utilisateur): String {
    if (c.estGroupe_ || c.titre_.isNotBlank()) return c.titre_.ifBlank { "Groupe" }
    val autre = participants(c).firstOrNull { it.utilisateur.available() && it.utilisateur_._id_ != u._id_ }
    return autre?.utilisateur_?.let { it.nom_.ifBlank { it.identifiant_ } } ?: "Utilisateur supprimé"
}

context(TmsScope)
private fun messageJson(m: Message, conversationId: Long): JsonObject {
    val r = Reaction.tms.lambda
    val reactions = Reaction.tms.with(r).lazy().filter(r.message eq m).build()
    val parEmoji = reactions.groupingBy { it.emoji_ }.eachCount()
    val pieceJointe = if (m.supprime_) null else try { m.piecesJointes_.firstOrNull() } catch (_: Throwable) { null }
    return buildJsonObject {
        put("id", m._id_)
        put("conversationId", conversationId)
        put("authorId", if (m.auteur.available()) m.auteur_._id_ else 0L)   // 0 : compte supprimé (D4)
        put("text", if (m.supprime_) "" else m.texte_)
        put("time", m.envoyeLe_)
        if (m.reponseA.available()) put("replyToId", m.reponseA_._id_)
        if (m.modifieLe_ > 0) put("edited", true)
        if (m.supprime_) put("deleted", true)
        if (pieceJointe != null) put("attachment", pieceJointe.nomFichier_)
        putJsonObject("reactions") { parEmoji.forEach { (emoji, nombre) -> put(emoji, nombre) } }
    }
}

/** Mes conversations : non lus, épinglée, sourdine, archivée et dernier message ; la plus récente en premier. */
@JsExport
@JsName("ngomaConversations")
fun ngomaConversations(cb: (String) -> Unit) {
    TGate.data {
        cb(protege("READ_FAILED") {
            val u = moi()
            val t = Participation.tms.lambda
            val miennes = Participation.tms.with(t).lazy().filter(t.utilisateur eq u).build()
                .filter { it.conversation.available() }
            val m = Message.tms.lambda
            val lignes = miennes.map { p ->
                val c = p.conversation_
                // Filtre « supprime eq false » retiré : le moteur web ne le reconnaît pas (incident I14).
                val messages = Message.tms.with(m).lazy().filter(m.conversation eq c).order(-m.envoyeLe).build()
                    .filter { !it.supprime_ }
                val nonLus = messages.count { it.envoyeLe_ > p.luJusquA_ && !(it.auteur.available() && it.auteur_._id_ == u._id_) }
                val dernier = messages.firstOrNull()
                c.dernierMessageLe_ to buildJsonObject {
                    put("id", c._id_)
                    put("title", titreAffiche(c, u))
                    put("unread", nonLus)
                    put("pinned", p.epinglee_)
                    put("muted", p.sourdine_)
                    put("archived", p.archivee_)
                    if (dernier != null) put("last", messageJson(dernier, c._id_))
                }
            }
            liste(lignes.sortedByDescending { it.first }.map { it.second })
        })
    }
}

/** Messages d'une conversation, du plus ancien au plus récent (participants seulement). */
@JsExport
@JsName("ngomaMessages")
fun ngomaMessages(conversationId: Double, cb: (String) -> Unit) {
    TGate.data {
        cb(protege("READ_FAILED") {
            val a = acces(conversationId)
            val m = Message.tms.lambda
            val messages = Message.tms.with(m).lazy().filter(m.conversation eq a.conversation).order(+m.envoyeLe).build()
            liste(messages.map { messageJson(it, a.conversation._id_) })
        })
    }
}

/** Envoyer : texte non vide ou pièce jointe ; réponse facultative à un message de la même conversation. */
@JsExport
@JsName("ngomaSend")
fun ngomaSend(conversationId: Double, texte: String, reponseAId: Double, pieceJointe: String, cb: (String) -> Unit) {
    TGate.data {
        cb(protege("WRITE_FAILED") {
            val a = acces(conversationId)
            val txt = texte.trim()
            val nomFichier = pieceJointe.trim()
            if (txt.isEmpty() && nomFichier.isEmpty()) refuse("MESSAGE_VIDE")
            val now = maintenant()
    
            val msg = Message()
            msg.conversation_ = a.conversation
            msg.auteur_ = a.moi
            msg.texte_ = txt
            msg.envoyeLe_ = now
            val cite = trouver(Message.tms, reponseAId)
            if (cite != null && cite.conversation.available() && cite.conversation_._id_ == a.conversation._id_) {
                msg.reponseA_ = cite
            }
            if (nomFichier.isNotEmpty()) {
                val media = Media()
                media.type_ = "fichier"          // l'écran fournit seulement le nom du fichier
                media.nomFichier_ = nomFichier
                media.proprietaire_ = a.moi
                media.creeLe_ = now
                Media.tms.save(media)
                msg.piecesJointes_ = listOf(media)      // une pièce jointe par message (l'écran n'en envoie qu'une)
            }
            Message.tms.save(msg)
    
            a.conversation.dernierMessageLe_ = now
            Conversation.tms.save(a.conversation)
            a.participation.luJusquA_ = now           // mon propre message est lu
            Participation.tms.save(a.participation)
            ok()
        })
    }
}

/** Modifier SON message (texte non vide). */
@JsExport
@JsName("ngomaEditMessage")
fun ngomaEditMessage(messageId: Double, texte: String, cb: (String) -> Unit) {
    TGate.data {
        cb(protege("WRITE_FAILED") {
            val msg = monMessage(messageId)
            val txt = texte.trim()
            if (txt.isEmpty()) refuse("MESSAGE_VIDE")
            msg.texte_ = txt
            msg.modifieLe_ = maintenant()
            Message.tms.save(msg)
            ok()
        })
    }
}

/** Supprimer SON message : il reste affiché « Message supprimé » (D3) ; ses réactions sont retirées. */
@JsExport
@JsName("ngomaRemoveMessage")
fun ngomaRemoveMessage(messageId: Double, cb: (String) -> Unit) {
    TGate.data {
        cb(protege("WRITE_FAILED") {
            val msg = monMessage(messageId)
            msg.supprime_ = true
            msg.texte_ = ""
            Message.tms.save(msg)
            val r = Reaction.tms.lambda
            supprimer(Reaction.tms, Reaction.tms.with(r).lazy().filter(r.message eq msg).build())
            ok()
        })
    }
}

/** Réagir (D5) : une réaction par personne ; un autre emoji la remplace, le même la retire. */
@JsExport
@JsName("ngomaReact")
fun ngomaReact(messageId: Double, emoji: String, cb: (String) -> Unit) {
    TGate.data {
        cb(protege("WRITE_FAILED") {
            val msg = trouver(Message.tms, messageId) ?: refuse("MESSAGE_INCONNU")
            if (msg.supprime_) refuse("MESSAGE_SUPPRIME")
            if (!msg.conversation.available()) refuse("CONVERSATION_INCONNUE")
            val a = acces(msg.conversation_._id_.toDouble())
            val r = Reaction.tms.lambda
            val existante = Reaction.tms.with(r).lazy().filter((r.message eq msg) and (r.utilisateur eq a.moi)).build().firstOrNull()
            when {
                existante == null -> {
                    val nouvelle = Reaction()
                    nouvelle.message_ = msg
                    nouvelle.utilisateur_ = a.moi
                    nouvelle.emoji_ = emoji
                    nouvelle.creeLe_ = maintenant()
                    Reaction.tms.save(nouvelle)
                }
                existante.emoji_ == emoji -> supprimer(Reaction.tms, listOf(existante))
                else -> {
                    existante.emoji_ = emoji
                    existante.creeLe_ = maintenant()
                    Reaction.tms.save(existante)
                }
            }
            ok()
        })
    }
}

/** Marquer comme lu jusqu'à maintenant (pour moi seulement). */
@JsExport
@JsName("ngomaMarkRead")
fun ngomaMarkRead(conversationId: Double, cb: (String) -> Unit) {
    TGate.data {
        cb(protege("WRITE_FAILED") {
            val a = acces(conversationId)
            a.participation.luJusquA_ = maintenant()
            Participation.tms.save(a.participation)
            ok()
        })
    }
}

/** Épingler, sourdine ou archiver (option = "pinned", "muted" ou "archived"), pour moi seulement. */
@JsExport
@JsName("ngomaSetOption")
fun ngomaSetOption(conversationId: Double, option: String, valeur: Boolean, cb: (String) -> Unit) {
    TGate.data {
        cb(protege("WRITE_FAILED") {
            val p = acces(conversationId).participation
            when (option) {
                "pinned" -> p.epinglee_ = valeur
                "muted" -> p.sourdine_ = valeur
                "archived" -> p.archivee_ = valeur
                else -> refuse("OPTION_INCONNUE")
            }
            Participation.tms.save(p)
            ok()
        })
    }
}

/**
 * Nouvelle conversation. Si le titre est le nom d'un utilisateur : discussion à deux
 * (on réutilise celle qui existe déjà). Sinon : groupe portant ce titre (D2). Renvoie {"id": …}.
 */
@JsExport
@JsName("ngomaCreateConversation")
fun ngomaCreateConversation(titre: String, cb: (String) -> Unit) {
    TGate.data {
        cb(protege("WRITE_FAILED") {
            val u = moi()
            val nom = titre.trim()
            if (nom.isEmpty()) refuse("TITRE_VIDE")
            val now = maintenant()
    
            // Comparaison en Kotlin : un nom peut contenir une apostrophe (N'Diaye), on ne le met pas dans une requête.
            val autre = Utilisateur.tms.all().firstOrNull { it._id_ != u._id_ && it.nom_.ifBlank { it.identifiant_ } == nom }
    
            if (autre != null) {
                val t = Participation.tms.lambda
                val existante = Participation.tms.with(t).lazy().filter(t.utilisateur eq u).build()
                    .filter { it.conversation.available() && !it.conversation_.estGroupe_ }
                    .map { it.conversation_ }
                    .firstOrNull { c -> participationDe(c, autre) != null }
                if (existante != null) return@protege buildJsonObject { put("id", existante._id_) }.toString()
            }
    
            val c = Conversation()
            c.titre_ = if (autre == null) nom else ""
            c.estGroupe_ = autre == null
            c.creeLe_ = now
            c.dernierMessageLe_ = now
            Conversation.tms.save(c)
    
            for (membre in listOfNotNull(u, autre)) {
                val p = Participation()
                p.utilisateur_ = membre
                p.conversation_ = c
                p.luJusquA_ = now
                Participation.tms.save(p)
            }
            buildJsonObject { put("id", c._id_) }.toString()
        })
    }
}
