package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.common.IntField
import ai.tambo.tmodeler.field.common.TextField
import ai.tambo.tmodeler.field.advanced.BoolField
import ai.tambo.tmodeler.field.advanced.ListField
import ai.tambo.tmodeler.field.advanced.ModelField
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

// Groupe B — Un message envoyé dans une conversation.
class Message : TModel<Message>() {

    var conversation = ModelField(Conversation::class)
    var auteur = ModelField(Utilisateur::class)
    var texte = TextField().default("")              // vide autorisé s'il y a une pièce jointe
    var reponseA = ModelField(Message::class)        // facultatif : message auquel on répond
    var piecesJointes = ListField(Media::class)      // photos, vidéos, documents (doc TModeler §23.3)
    var envoyeLe = IntField().default(0)             // ordre d'affichage (millisecondes)
    var modifieLe = IntField().default(0)            // 0 = jamais modifié ; sinon afficher « modifié »
    var supprime = BoolField().default(false)        // true = afficher « Message supprimé »

    @TMignore var conversation_ by conversation
    @TMignore var auteur_ by auteur
    @TMignore var texte_ by texte
    @TMignore var reponseA_ by reponseA
    @TMignore var piecesJointes_ by piecesJointes
    @TMignore var envoyeLe_ by envoyeLe
    @TMignore var modifieLe_ by modifieLe
    @TMignore var supprime_ by supprime

    companion object {
        val tms by lazy { Tms(Message::class) }
    }
}
