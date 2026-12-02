package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.common.IntField
import ai.tambo.tmodeler.field.common.TextField
import ai.tambo.tmodeler.field.advanced.ModelField
import ai.tambo.tmodeler.field.media.FileField
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

// Groupe A — Un fichier (photo, vidéo ou document) partagé par tous les modules :
// pièce jointe d'un message, média d'une publication, photo de profil.
// Le modèle porte la référence du fichier, jamais les octets (doc TModeler §14).
class Media : TModel<Media>() {

    var fichier = FileField()
    var type = TextField().default("fichier")       // "photo", "video" ou "fichier"
    var nomFichier = TextField().default("")         // nom d'origine du fichier
    var proprietaire = ModelField(Utilisateur::class) // qui l'a envoyé
    var creeLe = IntField().default(0)               // date d'envoi (millisecondes)

    @TMignore var fichier_ by fichier
    @TMignore var type_ by type
    @TMignore var nomFichier_ by nomFichier
    @TMignore var proprietaire_ by proprietaire
    @TMignore var creeLe_ by creeLe

    companion object {
        val tms by lazy { Tms(Media::class) }
    }
}
