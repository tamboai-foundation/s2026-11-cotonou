@file:OptIn(ExperimentalJsExport::class)

package ai.tambo.foundation.ngoma

import ai.tambo.foundation.ngoma.generated.registerAllTModels
import ai.tambo.foundation.ngoma.models.Note
import ai.tambo.tmodeler.ms.ext.*
import ai.tambo.tmodeler.scheduler.TGate
import ai.tambo.tmodeler.tmodelerInit
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport
import kotlin.js.JsName

/**
 * Point d'entrée Kotlin/Wasm : initialisation de TModeler et modèle d'exemple (Note).
 * Les fonctions des trois modules (compte, messagerie, vidéos) sont dans le dossier « pont ».
 *
 * Règle Foundation (02/12/2026) : jamais isave, idelete ni aucune fonction TModeler commençant par « i ».
 * Toute lecture ou écriture passe par TGate.data { … } ; le résultat revient à React par un callback (cb).
 */
object NGomaCore {
    // Incrémenter pour repartir d'une base vide dans tous les navigateurs.
    // 3 : ajout du modèle Session (F1-16).
    const val DB_VERSION = 3

    private var ready = false

    fun init(dbName: String): Boolean {
        if (ready) return true
        registerAllTModels()
        if (!tmodelerInit("$dbName-$DB_VERSION")) return false
        ready = true
        return true
    }

    // Correctif demandé par la Foundation : isave() remplacé par save() dans TGate.
    // Exactement le modèle donné par la Foundation (TGate.data + Note.tms.save).
    fun createNote(title: String, content: String): Double {
        TGate.data {
            val note = Note()
            note.title_ = title
            note.content_ = content
            Note.tms.save(note)
        }
        return 1.0
    }

    // Lecture dans TGate.data ; le nombre revient par le callback.
    fun noteCount(cb: (Double) -> Unit) {
        TGate.data {
            cb(Note.tms.all().size.toDouble())
        }
    }
}

@JsExport
@JsName("ngomaInit")
fun ngomaInit(dbName: String): Boolean = try {
    NGomaCore.init(dbName)
} catch (_: Throwable) {
    false
}

@JsExport
@JsName("ngomaCreateNote")
fun ngomaCreateNote(title: String, content: String): Double = NGomaCore.createNote(title, content)

@JsExport
@JsName("ngomaNoteCount")
fun ngomaNoteCount(cb: (Double) -> Unit) = NGomaCore.noteCount(cb)
