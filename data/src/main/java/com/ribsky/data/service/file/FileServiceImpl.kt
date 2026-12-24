package com.ribsky.data.service.file

import android.content.Context
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import com.ribsky.common.utils.internet.InternetManager
import com.ribsky.domain.exceptions.Exceptions
import java.io.File
import java.util.Date
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull

class FileServiceImpl(
    private val context: Context,
    private val storage: FirebaseStorage,
    val internetManager: InternetManager,
) : FileService {

    // Apart from the encrypted files that the versions up to 3.0.4 left in the cache under the same names
    private val folder get() = File(context.cacheDir, "content")

    private val keptFiles = KeptFiles(context)

    override suspend fun downloadAndGetFile(content: String): Result<File> = runCatching {
        val gsRef = storage.getReferenceFromUrl(content)
        val localFile = keptFiles.find(gsRef.name) ?: File(folder, gsRef.name)

        if (!localFile.exists()) {
            if (!internetManager.isOnline()) throw Exceptions.NoInternetException()
            // In a network without internet Firebase tries for ten minutes
            withTimeoutOrNull(DOWNLOAD_TIMEOUT) { download(gsRef, localFile) }
                ?: throw Exceptions.NoInternetException()
        } else if (localFile.isOld() && internetManager.isOnline()) {
            // The old copy stays in use when the update fails
            runCatching { withTimeout(UPDATE_TIMEOUT) { download(gsRef, localFile) } }
        }
        if (!localFile.exists()) throw Exceptions.UnknownException()
        localFile
    }

    private suspend fun download(gsRef: StorageReference, localFile: File) {
        val newFile = File.createTempFile("download", null, folder.apply { mkdirs() })
        val task = gsRef.getFile(newFile)
        try {
            task.await()
            check(newFile.renameTo(localFile)) { "Не вдалося зберегти файл" }
        } finally {
            task.cancel()
            newFile.delete()
        }
    }

    override fun isFileExists(content: String): Boolean {
        if (content.isBlank()) return false
        val gsRef = storage.getReferenceFromUrl(content)
        val localFile = keptFiles.find(gsRef.name) ?: File(folder, gsRef.name)
        return localFile.exists()
    }

    override suspend fun keep(content: String): Result<File> = downloadAndGetFile(content).mapCatching(keptFiles::add)

    override fun isKept(content: String): Boolean =
        content.isNotBlank() && keptFiles.find(storage.getReferenceFromUrl(content).name) != null

    override fun release(content: String) = keptFiles.remove(storage.getReferenceFromUrl(content).name)

    override suspend fun delete() {
        context.cacheDir.deleteRecursively()
        // The settings outlive a sign-out, and what belongs to the user is cleared in them apart
        context.filesDir.listFiles { file -> file.name != DATA_STORE }?.forEach { it.deleteRecursively() }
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
        const val DOWNLOAD_TIMEOUT = 30_000L

        // DataStore keeps its files in this folder
        private const val DATA_STORE = "datastore"
    }

}
