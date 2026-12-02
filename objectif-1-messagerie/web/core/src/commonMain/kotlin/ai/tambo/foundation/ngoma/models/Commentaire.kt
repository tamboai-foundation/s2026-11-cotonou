package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.common.IntField
import ai.tambo.tmodeler.field.common.TextField
import ai.tambo.tmodeler.field.advanced.ModelField
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

// Groupe C — Un commentaire sous une publication.
// Une RÉPONSE est un commentaire dont « parent » est rempli : pas besoin d'entité « Réponse ».
class Commentaire : TModel<Commentaire>() {

    var publication = ModelField(Publication::class)
    var auteur = ModelField(Utilisateur::class)
    var texte = TextField().default("")
    var parent = ModelField(Commentaire::class)      // facultatif : rempli = réponse à ce commentaire
    var creeLe = IntField().default(0)
    var modifieLe = IntField().default(0)            // 0 = jamais modifié

    @TMignore var publication_ by publication
    @TMignore var auteur_ by auteur
    @TMignore var texte_ by texte
    @TMignore var parent_ by parent
    @TMignore var creeLe_ by creeLe
    @TMignore var modifieLe_ by modifieLe

    companion object {
        val tms by lazy { Tms(Commentaire::class) }
    }
}
