package com.ribsky.data.service.file

import android.content.Context
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import com.ribsky.common.utils.internet.InternetManager
import com.ribsky.data.utils.crypto.CryptoManager
import com.ribsky.domain.exceptions.Exceptions
import java.io.File
import java.util.Date
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

class FileServiceImpl(
    private val context: Context,
    private val storage: FirebaseStorage,
    val internetManager: InternetManager,
    private val cryptoManager: CryptoManager,
) : FileService {

    override suspend fun downloadAndGetFile(content: String): Result<File> = runCatching {
        val gsRef = storage.getReferenceFromUrl(content)
        val localFile = File(context.cacheDir, gsRef.name)

        if (!localFile.exists()) {
            if (!internetManager.isOnline()) throw Exceptions.NoInternetException()
            download(gsRef, localFile)
        } else if (localFile.isOld() && internetManager.isOnline()) {
            // The old copy stays in use when the update fails
            runCatching { withTimeout(UPDATE_TIMEOUT) { download(gsRef, localFile) } }
        }
        if (!localFile.exists()) throw Exceptions.UnknownException()
        localFile
    }

    private suspend fun download(gsRef: StorageReference, localFile: File) {
        val newFile = File.createTempFile("download", null, context.cacheDir)
        val task = gsRef.getFile(newFile)
        try {
            task.await()
            check(newFile.renameTo(localFile)) { "Не вдалося зберегти файл" }
            // The file name is a part of the encryption, so the file is encrypted under its final name
            runCatching { cryptoManager.encryptFile(localFile) }.onFailure {
                localFile.delete()
                throw it
            }
        } finally {
            task.cancel()
            newFile.delete()
        }
    }

    override fun isFileExists(content: String): Boolean {
        if (content.isBlank()) return false
        val gsRef = storage.getReferenceFromUrl(content)
        val localFile = File(context.cacheDir, gsRef.name)
        return localFile.exists()
    }

    override suspend fun delete() {
        context.cacheDir.deleteRecursively()
        context.filesDir.deleteRecursively()
    }

    private fun File.isOld(): Boolean {
        val currentDate = Date().time
        val lastModified = lastModified()
        val diff = (currentDate - lastModified) / (1000 * 60 * 60 * 24)
        return diff >= OLD_FILE_DAYS
    }

    companion object {
        const val OLD_FILE_DAYS = 1
        const val UPDATE_TIMEOUT = 5_000L
    }

}
