@file:OptIn(ExperimentalJsExport::class)

package ai.tambo.foundation.ngoma.pont

import ai.tambo.foundation.ngoma.models.Commentaire
import ai.tambo.foundation.ngoma.models.JaimeCommentaire
import ai.tambo.foundation.ngoma.models.JaimePublication
import ai.tambo.foundation.ngoma.models.Participation
import ai.tambo.foundation.ngoma.models.Publication
import ai.tambo.foundation.ngoma.models.Reaction
import ai.tambo.foundation.ngoma.models.Session
import ai.tambo.foundation.ngoma.models.Utilisateur
import ai.tambo.tmodeler.field.operation.*
import ai.tambo.tmodeler.ms.ext.*
import ai.tambo.tmodeler.scheduler.TGate
import ai.tambo.tmodeler.scheduler.TmsScope
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport
import kotlin.js.JsName

/*
 * Groupe A — Module 1 : compte et gestion des utilisateurs (AccountBridge).
 * Règles : identifiant unique ; on ne modifie et on ne supprime que son propre compte ;
 * à la suppression, les messages restent (« Utilisateur supprimé », D4), tout le reste part.
 * Mot de passe : non vérifié en module 1 (décision D1, proposition « identifiant seul »).
 */

internal fun utilisateurJson(u: Utilisateur): JsonObject = buildJsonObject {
    put("id", u._id_)
    put("name", u.nom_.ifBlank { u.identifiant_ })
    put("bio", u.description_)
    put("joinedAt", u.creeLe_)
}

context(TmsScope)
private fun parIdentifiant(identifiant: String): Utilisateur? {
    val t = Utilisateur.tms.lambda
    return Utilisateur.tms.with(t).lazy().filter(t.identifiant eq identifiant).build().firstOrNull()
}

/** Identifiant normalisé ; refusé s'il est vide ou contient des caractères spéciaux. */
private fun identifiantValide(brut: String): String {
    val id = brut.trim().lowercase()
    if (id.isEmpty()) refuse("IDENTIFIANT_VIDE")
    if (id != texteRecherche(id) || id.contains(' ')) refuse("IDENTIFIANT_INVALIDE")
    return id
}

context(TmsScope)
private fun fermerSessions() {
    supprimer(Session.tms, Session.tms.all())
}

context(TmsScope)
private fun ouvrirSession(u: Utilisateur) {
    fermerSessions()
    val s = Session()
    s.utilisateur_ = u
    s.ouverteLe_ = maintenant()
    Session.tms.save(s)
}

/** Utilisateur de la session enregistrée, ou "null" : appelé au démarrage (restoreSession). */
@JsExport
@JsName("ngomaSessionUser")
fun ngomaSessionUser(cb: (String) -> Unit) {
    TGate.data {
        cb(protege("READ_FAILED") { moiOuNull()?.let { utilisateurJson(it).toString() } ?: "null" })
    }
}

/** Créer un compte (identifiant unique) puis ouvrir la session. */
@JsExport
@JsName("ngomaRegister")
fun ngomaRegister(nom: String, identifiant: String, cb: (String) -> Unit) {
    TGate.data {
        cb(protege("WRITE_FAILED") {
            val id = identifiantValide(identifiant)
            if (parIdentifiant(id) != null) refuse("IDENTIFIANT_PRIS")
            val u = Utilisateur()
            u.identifiant_ = id
            u.nom_ = nom.trim().ifEmpty { id }
            u.description_ = ""
            u.creeLe_ = maintenant()
            Utilisateur.tms.save(u)
            val enregistre = parIdentifiant(id) ?: refuse("WRITE_FAILED")
            ouvrirSession(enregistre)
            utilisateurJson(enregistre).toString()
        })
    }
}

/** Se connecter avec un identifiant existant. */
@JsExport
@JsName("ngomaLogin")
fun ngomaLogin(identifiant: String, cb: (String) -> Unit) {
    TGate.data {
        cb(protege("READ_FAILED") {
            val u = parIdentifiant(identifiantValide(identifiant)) ?: refuse("COMPTE_INCONNU")
            ouvrirSession(u)
            utilisateurJson(u).toString()
        })
    }
}

@JsExport
@JsName("ngomaLogout")
fun ngomaLogout(cb: (String) -> Unit) {
    TGate.data {
        cb(protege("WRITE_FAILED") {
            fermerSessions()
            ok()
        })
    }
}

/** Liste des utilisateurs, filtrée par nom, description ou identifiant ; triée par nom. */
@JsExport
@JsName("ngomaUsers")
fun ngomaUsers(recherche: String, cb: (String) -> Unit) {
    TGate.data {
        cb(protege("READ_FAILED") {
            val t = Utilisateur.tms.lambda
            val q = texteRecherche(recherche)
            val trouves = if (q.isEmpty()) {
                Utilisateur.tms.with(t).lazy().filter().order(+t.nom).build()
            } else {
                Utilisateur.tms.with(t).lazy()
                    .filter((t.nom like "%$q%") or (t.description like "%$q%") or (t.identifiant like "%$q%"))
                    .order(+t.nom)
                    .build()
            }
            liste(trouves.map { utilisateurJson(it) })
        })
    }
}

/** Modifier SON profil : nom (non vide) et description. */
@JsExport
@JsName("ngomaUpdateProfile")
fun ngomaUpdateProfile(nom: String, description: String, cb: (String) -> Unit) {
    TGate.data {
        cb(protege("WRITE_FAILED") {
            val u = moi()
            if (nom.isNotBlank()) u.nom_ = nom.trim()
            u.description_ = description.trim()
            Utilisateur.tms.save(u)
            utilisateurJson(u).toString()
        })
    }
}

/**
 * Supprimer SON compte. Ordre : publications (avec leurs commentaires et j'aime), commentaires,
 * j'aime, réactions, participations, session, puis l'utilisateur. Les messages sont conservés (D4).
 */
@JsExport
@JsName("ngomaDeleteAccount")
fun ngomaDeleteAccount(cb: (String) -> Unit) {
    TGate.data {
        cb(protege("WRITE_FAILED") {
            val u = moi()
    
            val p = Publication.tms.lambda
            Publication.tms.with(p).lazy().filter(p.auteur eq u).build().forEach { supprimerPublicationEnCascade(it) }
    
            val c = Commentaire.tms.lambda
            Commentaire.tms.with(c).lazy().filter(c.auteur eq u).build().forEach {
                // une réponse a pu partir avec son commentaire parent : on vérifie qu'elle existe encore
                if (trouver(Commentaire.tms, it._id_.toDouble()) != null) supprimerCommentaireEnCascade(it)
            }
    
            val jp = JaimePublication.tms.lambda
            supprimer(JaimePublication.tms, JaimePublication.tms.with(jp).lazy().filter(jp.utilisateur eq u).build())
    
            val jc = JaimeCommentaire.tms.lambda
            supprimer(JaimeCommentaire.tms, JaimeCommentaire.tms.with(jc).lazy().filter(jc.utilisateur eq u).build())
    
            val r = Reaction.tms.lambda
            supprimer(Reaction.tms, Reaction.tms.with(r).lazy().filter(r.utilisateur eq u).build())
    
            val pa = Participation.tms.lambda
            supprimer(Participation.tms, Participation.tms.with(pa).lazy().filter(pa.utilisateur eq u).build())
    
            fermerSessions()
            supprimer(Utilisateur.tms, listOf(u))
            ok()
        })
    }
}
