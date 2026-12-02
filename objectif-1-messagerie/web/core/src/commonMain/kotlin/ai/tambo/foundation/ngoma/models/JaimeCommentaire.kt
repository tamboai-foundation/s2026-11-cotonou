package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.common.IntField
import ai.tambo.tmodeler.field.advanced.ModelField
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

// Groupe C — « J'aime » sur un commentaire (même règle que JaimePublication).
class JaimeCommentaire : TModel<JaimeCommentaire>() {

    var commentaire = ModelField(Commentaire::class)
    var utilisateur = ModelField(Utilisateur::class)
    var creeLe = IntField().default(0)

    @TMignore var commentaire_ by commentaire
    @TMignore var utilisateur_ by utilisateur
    @TMignore var creeLe_ by creeLe

    companion object {
        val tms by lazy { Tms(JaimeCommentaire::class) }
    }
}
