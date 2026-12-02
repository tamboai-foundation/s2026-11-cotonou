package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.common.IntField
import ai.tambo.tmodeler.field.advanced.ModelField
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

// Groupe C — « J'aime » sur une publication. Un seul par personne ;
// aimer à nouveau retire le j'aime. Le nombre de j'aime se calcule par requête.
class JaimePublication : TModel<JaimePublication>() {

    var publication = ModelField(Publication::class)
    var utilisateur = ModelField(Utilisateur::class)
    var creeLe = IntField().default(0)

    @TMignore var publication_ by publication
    @TMignore var utilisateur_ by utilisateur
    @TMignore var creeLe_ by creeLe

    companion object {
        val tms by lazy { Tms(JaimePublication::class) }
    }
}
