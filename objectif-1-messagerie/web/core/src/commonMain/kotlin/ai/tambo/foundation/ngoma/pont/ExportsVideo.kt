@file:OptIn(ExperimentalJsExport::class)

package ai.tambo.foundation.ngoma.pont

import ai.tambo.foundation.ngoma.models.Commentaire
import ai.tambo.foundation.ngoma.models.JaimeCommentaire
import ai.tambo.foundation.ngoma.models.JaimePublication
import ai.tambo.foundation.ngoma.models.Media
import ai.tambo.foundation.ngoma.models.Publication
import ai.tambo.foundation.ngoma.models.Utilisateur
import ai.tambo.tmodeler.field.operation.*
import ai.tambo.tmodeler.ms.ext.*
import ai.tambo.tmodeler.scheduler.TGate
import ai.tambo.tmodeler.scheduler.TmsScope
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport
import kotlin.js.JsName

/*
 * Groupe C — Module 3 : publications, j'aime, commentaires et réponses (VideoBridge).
 * Règles : une publication a une légende ou un média ; seul l'auteur modifie ou supprime
 * sa publication et ses commentaires ; un seul j'aime par personne (aimer à nouveau le retire) ;
 * une réponse se rattache toujours au commentaire principal (un seul niveau, D6) ;
 * supprimer une publication ou un commentaire supprime aussi ce qui en dépend (cascades).
 */

context(TmsScope)
private fun maPublication(id: Double, u: Utilisateur): Publication {
    val p = trouver(Publication.tms, id) ?: refuse("PUBLICATION_INCONNUE")
    if (!p.auteur.available() || p.auteur_._id_ != u._id_) refuse("PAS_AUTEUR")
    return p
}

context(TmsScope)
private fun monCommentaire(id: Double, u: Utilisateur): Commentaire {
    val c = trouver(Commentaire.tms, id) ?: refuse("COMMENTAIRE_INCONNU")
    if (!c.auteur.available() || c.auteur_._id_ != u._id_) refuse("PAS_AUTEUR")
    return c
}

context(TmsScope)
private fun publicationJson(p: Publication): JsonObject {
    val j = JaimePublication.tms.lambda
    val jaimes = JaimePublication.tms.with(j).lazy().filter(j.publication eq p).build()
    return buildJsonObject {
        put("id", p._id_)
        put("authorId", if (p.auteur.available()) p.auteur_._id_ else 0L)
        put("caption", p.legende_)
        put("mediaUrl", "")                                   // l'URL est fournie côté React (voir tmVideo.ts)
        if (p.media.available()) {
            put("mediaId", p.media_._id_)
            put("mediaKind", if (p.media_.type_ == "photo") "image" else "video")
            put("mediaName", p.media_.nomFichier_)
        }
        put("time", p.creeLe_)
        if (p.modifieLe_ > 0) put("edited", true)
        putJsonArray("likes") {
            jaimes.filter { it.utilisateur.available() }.forEach { add(it.utilisateur_._id_) }
        }
    }
}

context(TmsScope)
private fun commentaireJson(c: Commentaire, publicationId: Long): JsonObject {
    val j = JaimeCommentaire.tms.lambda
    val jaimes = JaimeCommentaire.tms.with(j).lazy().filter(j.commentaire eq c).build()
    return buildJsonObject {
        put("id", c._id_)
        put("postId", publicationId)
        put("authorId", if (c.auteur.available()) c.auteur_._id_ else 0L)
        put("text", c.texte_)
        put("time", c.creeLe_)
        if (c.parent.available()) put("parentId", c.parent_._id_)
        if (c.modifieLe_ > 0) put("edited", true)
        putJsonArray("likes") {
            jaimes.filter { it.utilisateur.available() }.forEach { add(it.utilisateur_._id_) }
        }
    }
}

/** Fil : toutes les publications (auteurId = 0) ou celles d'un auteur ; la plus récente en premier. */
@JsExport
@JsName("ngomaPosts")
fun ngomaPosts(auteurId: Double, cb: (String) -> Unit) {
    TGate.data {
        cb(protege("READ_FAILED") {
            val t = Publication.tms.lambda
            val publications = if (auteurId <= 0.0) {
                Publication.tms.with(t).lazy().filter().order(-t.creeLe).build()
            } else {
                val auteur = trouver(Utilisateur.tms, auteurId) ?: return@protege "[]"
                Publication.tms.with(t).lazy().filter(t.auteur eq auteur).order(-t.creeLe).build()
            }
            liste(publications.map { publicationJson(it) })
        })
    }
}

/** Publier : légende et/ou média (nom et type MIME du fichier choisi). */
@JsExport
@JsName("ngomaPublish")
fun ngomaPublish(legende: String, nomFichier: String, typeMime: String, cb: (String) -> Unit) {
    TGate.data {
        cb(protege("WRITE_FAILED") {
            val u = moi()
            val texte = legende.trim()
            val fichier = nomFichier.trim()
            if (texte.isEmpty() && fichier.isEmpty()) refuse("PUBLICATION_VIDE")
            val now = maintenant()
    
            val p = Publication()
            p.auteur_ = u
            p.legende_ = texte
            p.creeLe_ = now
            if (fichier.isNotEmpty()) {
                val media = Media()
                media.type_ = if (typeMime.startsWith("image/")) "photo" else "video"
                media.nomFichier_ = fichier
                media.proprietaire_ = u
                media.creeLe_ = now
                Media.tms.save(media)
                p.media_ = media
            }
            Publication.tms.save(p)
            publicationJson(p).toString()
        })
    }
}

/** Modifier la légende de SA publication. */
@JsExport
@JsName("ngomaEditPost")
fun ngomaEditPost(publicationId: Double, legende: String, cb: (String) -> Unit) {
    TGate.data {
        cb(protege("WRITE_FAILED") {
            val p = maPublication(publicationId, moi())
            val texte = legende.trim()
            if (texte.isEmpty() && !p.media.available()) refuse("PUBLICATION_VIDE")
            p.legende_ = texte
            p.modifieLe_ = maintenant()
            Publication.tms.save(p)
            ok()
        })
    }
}

/** Supprimer SA publication, avec son média, ses commentaires et ses j'aime. */
@JsExport
@JsName("ngomaRemovePost")
fun ngomaRemovePost(publicationId: Double, cb: (String) -> Unit) {
    TGate.data {
        cb(protege("WRITE_FAILED") {
            supprimerPublicationEnCascade(maPublication(publicationId, moi()))
            ok()
        })
    }
}

/** J'aime / je n'aime plus une publication. */
@JsExport
@JsName("ngomaToggleLike")
fun ngomaToggleLike(publicationId: Double, cb: (String) -> Unit) {
    TGate.data {
        cb(protege("WRITE_FAILED") {
            val u = moi()
            val p = trouver(Publication.tms, publicationId) ?: refuse("PUBLICATION_INCONNUE")
            val j = JaimePublication.tms.lambda
            val existant = JaimePublication.tms.with(j).lazy().filter((j.publication eq p) and (j.utilisateur eq u)).build()
            if (existant.isNotEmpty()) {
                supprimer(JaimePublication.tms, existant)
            } else {
                val jaime = JaimePublication()
                jaime.publication_ = p
                jaime.utilisateur_ = u
                jaime.creeLe_ = maintenant()
                JaimePublication.tms.save(jaime)
            }
            ok()
        })
    }
}

/** Commentaires d'une publication, du plus ancien au plus récent. */
@JsExport
@JsName("ngomaComments")
fun ngomaComments(publicationId: Double, cb: (String) -> Unit) {
    TGate.data {
        cb(protege("READ_FAILED") {
            val p = trouver(Publication.tms, publicationId) ?: return@protege "[]"
            val c = Commentaire.tms.lambda
            val commentaires = Commentaire.tms.with(c).lazy().filter(c.publication eq p).order(+c.creeLe).build()
            liste(commentaires.map { commentaireJson(it, p._id_) })
        })
    }
}

/** Commenter, ou répondre (parentId > 0) : la réponse va toujours au commentaire principal (D6). */
@JsExport
@JsName("ngomaAddComment")
fun ngomaAddComment(publicationId: Double, texte: String, parentId: Double, cb: (String) -> Unit) {
    TGate.data {
        cb(protege("WRITE_FAILED") {
            val u = moi()
            val p = trouver(Publication.tms, publicationId) ?: refuse("PUBLICATION_INCONNUE")
            val txt = texte.trim()
            if (txt.isEmpty()) refuse("COMMENTAIRE_VIDE")
    
            var parent = trouver(Commentaire.tms, parentId)
            if (parent != null) {
                if (!parent.publication.available() || parent.publication_._id_ != p._id_) refuse("PARENT_INVALIDE")
                if (parent.parent.available()) parent = parent.parent_        // un seul niveau (D6)
            }
    
            val c = Commentaire()
            c.publication_ = p
            c.auteur_ = u
            c.texte_ = txt
            c.creeLe_ = maintenant()
            if (parent != null) c.parent_ = parent
            Commentaire.tms.save(c)
            ok()
        })
    }
}

/** Modifier SON commentaire. */
@JsExport
@JsName("ngomaEditComment")
fun ngomaEditComment(commentaireId: Double, texte: String, cb: (String) -> Unit) {
    TGate.data {
        cb(protege("WRITE_FAILED") {
            val c = monCommentaire(commentaireId, moi())
            val txt = texte.trim()
            if (txt.isEmpty()) refuse("COMMENTAIRE_VIDE")
            c.texte_ = txt
            c.modifieLe_ = maintenant()
            Commentaire.tms.save(c)
            ok()
        })
    }
}

/** Supprimer SON commentaire, avec ses réponses et ses j'aime. */
@JsExport
@JsName("ngomaRemoveComment")
fun ngomaRemoveComment(commentaireId: Double, cb: (String) -> Unit) {
    TGate.data {
        cb(protege("WRITE_FAILED") {
            supprimerCommentaireEnCascade(monCommentaire(commentaireId, moi()))
            ok()
        })
    }
}

/** J'aime / je n'aime plus un commentaire. */
@JsExport
@JsName("ngomaToggleCommentLike")
fun ngomaToggleCommentLike(commentaireId: Double, cb: (String) -> Unit) {
    TGate.data {
        cb(protege("WRITE_FAILED") {
            val u = moi()
            val c = trouver(Commentaire.tms, commentaireId) ?: refuse("COMMENTAIRE_INCONNU")
            val j = JaimeCommentaire.tms.lambda
            val existant = JaimeCommentaire.tms.with(j).lazy().filter((j.commentaire eq c) and (j.utilisateur eq u)).build()
            if (existant.isNotEmpty()) {
                supprimer(JaimeCommentaire.tms, existant)
            } else {
                val jaime = JaimeCommentaire()
                jaime.commentaire_ = c
                jaime.utilisateur_ = u
                jaime.creeLe_ = maintenant()
                JaimeCommentaire.tms.save(jaime)
            }
            ok()
        })
    }
}
