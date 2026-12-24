package com.ribsky.data.repository

import android.content.Context
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.bumptech.glide.Glide
import com.google.firebase.storage.FirebaseStorage
import com.ribsky.core.storage.Storage
import com.ribsky.data.service.file.FileService
import com.ribsky.data.service.file.readContent
import com.ribsky.data.utils.moshi.Adapters
import com.ribsky.domain.model.content.BaseContentModel
import com.ribsky.domain.model.offline.OfflineFile
import com.ribsky.domain.repository.LessonRepository
import com.ribsky.domain.repository.OfflineRepository
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible

class OfflineRepositoryImpl(
    private val context: Context,
    private val firebaseStorage: FirebaseStorage,
    private val fileService: FileService,
    private val lessonRepository: LessonRepository,
    private val storage: Storage,
) : OfflineRepository {

    // A sign-out deletes the files and this list together
    override fun getTopics(): Set<String> = storage[PREF_TOPICS].orEmpty()

    @Synchronized
    override fun setTopic(id: String, isOffline: Boolean) {
        storage[PREF_TOPICS] = if (isOffline) getTopics() + id else getTopics() - id
    }

    override suspend fun keep(file: OfflineFile): Result<Unit> {
        if (fileService.isKept(file.content)) return fileService.downloadAndGetFile(file.content).map { }
        // It is read first, so a broken file is never kept
        return read(file).mapCatching { fileService.keep(file.content).getOrThrow() }
    }

    private suspend fun read(file: OfflineFile): Result<Any> = when (file.type) {
        OfflineFile.Type.LESSON -> lessonRepository.getContent(file.content).onSuccess { loadImages(it) }
        OfflineFile.Type.TEST -> fileService.readContent(file.content, Adapters.words)
        OfflineFile.Type.STRESS -> fileService.readContent(file.content, Adapters.stressWords)
    }

    // Glide has a cache of its own that the system may clean. A lesson works without its pictures too
    private suspend fun loadImages(content: BaseContentModel) = content.content
        .filterIsInstance<BaseContentModel.BaseContentType.Image>()
        .forEach { image ->
            runCatching {
                val request = Glide.with(context).downloadOnly().load(firebaseStorage.getReferenceFromUrl(image.url)).submit()
                runInterruptible(Dispatchers.IO) { request.get(IMAGE_TIMEOUT, TimeUnit.SECONDS) }
            }
        }

    override fun isKept(content: String): Boolean = fileService.isKept(content)

    override fun release(content: String) = fileService.release(content)

    private companion object {
        const val IMAGE_TIMEOUT = 20L

        val PREF_TOPICS = stringSetPreferencesKey("offline_topics")
    }
}
