package ai.tambo.foundation.ngoma.pont

import ai.tambo.foundation.ngoma.models.Commentaire
import ai.tambo.foundation.ngoma.models.JaimeCommentaire
import ai.tambo.foundation.ngoma.models.JaimePublication
import ai.tambo.foundation.ngoma.models.Media
import ai.tambo.foundation.ngoma.models.Publication
import ai.tambo.foundation.ngoma.models.Session
import ai.tambo.foundation.ngoma.models.Utilisateur
import ai.tambo.tmodeler.field.operation.*
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.ms.Tms
import ai.tambo.tmodeler.ms.ext.*
import ai.tambo.tmodeler.scheduler.TmsScope
import kotlinx.datetime.Clock
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/*
 * Outils communs aux trois modules (groupe A, PR 1). Les groupes B et C les utilisent sans les modifier.
 *
 * Contrat avec React (doc TModeler Web §8) :
 *  - entrées simples : String, Boolean, Double ; une entrée facultative vaut "" ou 0 ;
 *  - chaque fonction reçoit un callback cb : le résultat JSON lui est remis à la fin de TGate.data
 *    (TGate.dataResult est une fonction suspend : on ne peut pas l'appeler depuis une fonction exportée) ;
 *  - sorties en JSON (String) ; une erreur vaut {"error":"CODE_STABLE"} ;
 *  - identifiants = _id_ local, transmis en nombre (Double côté JS).
 *
 * Règle Foundation : toute opération de données dans TGate.data { … } (dans chaque export),
 * ou dans une fonction marquée context(TmsScope). Jamais de fonction TModeler commençant par « i ».
 */

// ---------- JSON et erreurs ----------

internal fun maintenant(): Long = Clock.System.now().toEpochMilliseconds()

internal fun erreur(code: String): String = buildJsonObject { put("error", code) }.toString()

internal fun ok(): String = buildJsonObject { put("ok", true) }.toString()

internal fun liste(objets: List<JsonObject>): String = JsonArray(objets).toString()

/** Refus d'une règle métier : le code est renvoyé tel quel à React. */
internal class Refus(val code: String) : Exception(code)

internal fun refuse(code: String): Nothing = throw Refus(code)

/**
 * Exécute le bloc et transforme toute exception en {"error":...}.
 * Une exception dans TGate peut passer inaperçue (doc §23.1) : on l'affiche donc dans la console du navigateur.
 */
internal inline fun protege(codeParDefaut: String, bloc: () -> String): String = try {
    bloc()
} catch (e: Refus) {
    erreur(e.code)
} catch (e: Throwable) {
    println("NGoma [$codeParDefaut] ${e::class.simpleName}: ${e.message}")
    erreur(codeParDefaut)
}

/** Garde un texte utilisable dans une recherche : lettres, chiffres, espace et @ . + - _ */
internal fun texteRecherche(s: String): String =
    s.trim().filter { it.isLetterOrDigit() || it == ' ' || it == '@' || it == '.' || it == '+' || it == '-' || it == '_' }

// ---------- Accès aux données : trois points uniques ----------
// Si la compilation signale une erreur sur get(...) ou delete(...), on ne corrige qu'ici.

/** Un objet par son identifiant local (_id_), ou null s'il n'existe pas. */
context(TmsScope)
internal fun <T : TModel<T>> trouver(tms: Tms<T>, id: Double): T? {
    if (id <= 0.0) return null
    val cle = id.toLong()
    return try {
        tms.get(cle)?.takeIf { it._id_ == cle }
    } catch (_: Throwable) {
        null
    }
}

/** Suppression locale directe, comme demandé par la Foundation : X.tms.delete(true, objets). */
context(TmsScope)
internal fun <T : TModel<T>> supprimer(tms: Tms<T>, objets: List<T>) {
    if (objets.isNotEmpty()) tms.delete(true, objets)
}

// ---------- Session : qui est connecté ? ----------

context(TmsScope)
internal fun moiOuNull(): Utilisateur? {
    val session = Session.tms.all().lastOrNull() ?: return null
    return if (session.utilisateur.available()) session.utilisateur_ else null
}

/** L'utilisateur connecté ; refuse l'action si personne n'est connecté. */
context(TmsScope)
internal fun moi(): Utilisateur = moiOuNull() ?: refuse("NON_CONNECTE")

// ---------- Suppressions en cascade (conception F1-15, « Cascades ») ----------

/** Un commentaire, ses réponses et leurs j'aime. */
context(TmsScope)
internal fun supprimerCommentaireEnCascade(c: Commentaire) {
    val r = Commentaire.tms.lambda
    val reponses = Commentaire.tms.with(r).lazy().filter(r.parent eq c).build()
    reponses.forEach { supprimerCommentaireEnCascade(it) }

    val j = JaimeCommentaire.tms.lambda
    supprimer(JaimeCommentaire.tms, JaimeCommentaire.tms.with(j).lazy().filter(j.commentaire eq c).build())
    supprimer(Commentaire.tms, listOf(c))
}

/** Une publication, son média, ses commentaires et ses j'aime. */
context(TmsScope)
internal fun supprimerPublicationEnCascade(p: Publication) {
    val c = Commentaire.tms.lambda
    Commentaire.tms.with(c).lazy().filter(c.publication eq p).build()
        .filter { !it.parent.available() }                // les réponses partent avec leur commentaire
        .forEach { supprimerCommentaireEnCascade(it) }

    val j = JaimePublication.tms.lambda
    supprimer(JaimePublication.tms, JaimePublication.tms.with(j).lazy().filter(j.publication eq p).build())

    val media: Media? = if (p.media.available()) p.media_ else null
    supprimer(Publication.tms, listOf(p))
    if (media != null) supprimer(Media.tms, listOf(media))
}
