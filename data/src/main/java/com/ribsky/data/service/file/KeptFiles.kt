package com.ribsky.data.service.file

import android.content.Context
import java.io.File

/** The files of the topics that work without the internet. The system may clean the cache at any time, but not this folder. */
class KeptFiles(private val context: Context) {

    private val folder get() = File(context.filesDir, "content")

    fun find(name: String): File? = File(folder, name).takeIf { it.exists() }

    /** Copies the file: the lesson may be read from the cache right now. */
    fun add(file: File): File {
        find(file.name)?.let { return it }
        val newFile = File.createTempFile("keep", null, folder.apply { mkdirs() })
        try {
            file.copyTo(newFile, overwrite = true)
            // The age says when the file has to be updated
            newFile.setLastModified(file.lastModified())
            return File(folder, file.name).also { check(newFile.renameTo(it)) { "Не вдалося зберегти файл" } }
        } finally {
            newFile.delete()
        }
    }

    fun remove(name: String) {
        find(name)?.delete()
    }
}
