package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.common.IntField
import ai.tambo.tmodeler.field.advanced.ModelField
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

// Groupe A (F1-16) — L'utilisateur connecté sur ce navigateur.
// Doc TModeler §7 : tout ce qui doit survivre à un rechargement est un modèle,
// jamais du localStorage écrit à la main. Une seule ligne au plus.
class Session : TModel<Session>() {

    var utilisateur = ModelField(Utilisateur::class)
    var ouverteLe = IntField().default(0)            // millisecondes

    @TMignore var utilisateur_ by utilisateur
    @TMignore var ouverteLe_ by ouverteLe

    companion object {
        val tms by lazy { Tms(Session::class) }
    }
}
