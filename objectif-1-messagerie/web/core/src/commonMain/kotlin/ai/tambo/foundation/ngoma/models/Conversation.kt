package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.common.IntField
import ai.tambo.tmodeler.field.common.TextField
import ai.tambo.tmodeler.field.advanced.BoolField
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

// Groupe B — Une discussion, à deux ou en groupe.
// Les choix personnels (épingler, archiver, lu...) ne sont PAS ici : voir Participation.
class Conversation : TModel<Conversation>() {

    var titre = TextField().default("")              // nom d'un groupe ; vide pour une discussion à deux
    var estGroupe = BoolField().default(false)
    var creeLe = IntField().default(0)               // millisecondes
    var dernierMessageLe = IntField().default(0)     // trie la liste, la plus récente en haut

    @TMignore var titre_ by titre
    @TMignore var estGroupe_ by estGroupe
    @TMignore var creeLe_ by creeLe
    @TMignore var dernierMessageLe_ by dernierMessageLe

    companion object {
        val tms by lazy { Tms(Conversation::class) }
    }
}
