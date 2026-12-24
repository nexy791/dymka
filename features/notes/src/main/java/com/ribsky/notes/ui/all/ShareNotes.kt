package com.ribsky.notes.ui.all

import android.content.Context
import androidx.core.app.ShareCompat
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

// The system does not pass a bigger text to another app
private const val MAX_TEXT = 100_000

/** Sends all notes as a text, very many of them as a file with this text. */
suspend fun Context.shareNotes(text: String) {
    val intent = ShareCompat.IntentBuilder(this).setType("text/plain").setChooserTitle("Поділитися конспектом")
    if (text.length <= MAX_TEXT) {
        intent.setText(text)
    } else {
        val file = withContext(Dispatchers.IO) {
            File(cacheDir, "konspekt.txt").apply { writeText(text) }
        }
        intent.setStream(FileProvider.getUriForFile(this, packageName, file))
    }
    intent.startChooser()
}
