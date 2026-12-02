package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.common.IntField
import ai.tambo.tmodeler.field.advanced.BoolField
import ai.tambo.tmodeler.field.advanced.ModelField
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

// Groupe B — Un utilisateur DANS une conversation.
// Épingler, mettre en sourdine, archiver et « lu » sont des choix personnels :
// si Awa archive une conversation, elle ne disparaît pas chez Kofi.
class Participation : TModel<Participation>() {

    var utilisateur = ModelField(Utilisateur::class)
    var conversation = ModelField(Conversation::class)
    var epinglee = BoolField().default(false)      // filtre « Épinglées »
    var sourdine = BoolField().default(false)      // pas de notification
    var archivee = BoolField().default(false)      // filtre « Archivées »
    var luJusquA = IntField().default(0)           // messages plus récents = « Non lus »

    @TMignore var utilisateur_ by utilisateur
    @TMignore var conversation_ by conversation
    @TMignore var epinglee_ by epinglee
    @TMignore var sourdine_ by sourdine
    @TMignore var archivee_ by archivee
    @TMignore var luJusquA_ by luJusquA

    companion object {
        val tms by lazy { Tms(Participation::class) }
    }
}
