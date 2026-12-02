package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.common.IntField
import ai.tambo.tmodeler.field.common.TextField
import ai.tambo.tmodeler.field.advanced.ModelField
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

// Groupe B — Un emoji posé sur un message. Règle : une seule réaction
// par personne et par message (réagir à nouveau remplace l'emoji).
class Reaction : TModel<Reaction>() {

    var message = ModelField(Message::class)
    var utilisateur = ModelField(Utilisateur::class)
    var emoji = TextField().default("")
    var creeLe = IntField().default(0)

    @TMignore var message_ by message
    @TMignore var utilisateur_ by utilisateur
    @TMignore var emoji_ by emoji
    @TMignore var creeLe_ by creeLe

    companion object {
        val tms by lazy { Tms(Reaction::class) }
    }
}
