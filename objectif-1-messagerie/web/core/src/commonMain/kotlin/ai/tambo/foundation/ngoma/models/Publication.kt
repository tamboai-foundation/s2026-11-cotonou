package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.common.IntField
import ai.tambo.tmodeler.field.common.TextField
import ai.tambo.tmodeler.field.advanced.ModelField
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

// Groupe C — Une publication du fil « Vidéos » : une légende, et une photo
// ou une vidéo facultative. « Mes vidéos » = les publications dont je suis l'auteur.
class Publication : TModel<Publication>() {

    var auteur = ModelField(Utilisateur::class)
    var legende = TextField().default("")            // obligatoire dans l'app (une légende seule suffit)
    var media = ModelField(Media::class)             // facultatif : lire après media.available()
    var creeLe = IntField().default(0)               // ordre du fil (millisecondes)
    var modifieLe = IntField().default(0)            // 0 = légende jamais modifiée

    @TMignore var auteur_ by auteur
    @TMignore var legende_ by legende
    @TMignore var media_ by media
    @TMignore var creeLe_ by creeLe
    @TMignore var modifieLe_ by modifieLe

    companion object {
        val tms by lazy { Tms(Publication::class) }
    }
}
