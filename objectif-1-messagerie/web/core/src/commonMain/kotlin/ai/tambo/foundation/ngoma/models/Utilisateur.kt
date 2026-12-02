package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.common.IntField
import ai.tambo.tmodeler.field.common.TextField
import ai.tambo.tmodeler.field.advanced.ModelField
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

// Groupe A — La personne qui utilise NGoma. Auteur de tous les messages,
// publications, commentaires, j'aime et réactions.
class Utilisateur : TModel<Utilisateur>() {

    var identifiant = TextField().unique().default("") // sert à se connecter, unique
    var nom = TextField().default("")                   // nom affiché, modifiable (Profil)
    var description = TextField().default("")           // courte présentation (Profil)
    var photoProfil = ModelField(Media::class)          // facultative : lire après photoProfil.available()
    var creeLe = IntField().default(0)                  // date d'inscription (millisecondes)

    @TMignore var identifiant_ by identifiant
    @TMignore var nom_ by nom
    @TMignore var description_ by description
    @TMignore var photoProfil_ by photoProfil
    @TMignore var creeLe_ by creeLe

    companion object {
        val tms by lazy { Tms(Utilisateur::class) }
    }
}
