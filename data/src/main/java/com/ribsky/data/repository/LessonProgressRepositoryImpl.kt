package com.ribsky.data.repository

import androidx.datastore.preferences.core.stringPreferencesKey
import com.ribsky.core.storage.Storage
import com.ribsky.data.model.LessonProgressApiModel
import com.ribsky.data.utils.moshi.Adapters
import com.ribsky.domain.model.lesson.LessonProgress
import com.ribsky.domain.repository.LessonProgressRepository

class LessonProgressRepositoryImpl(
    private val storage: Storage,
) : LessonProgressRepository {

    // A place that cannot be read is the same as no place, the lesson starts from the beginning
    override fun getProgress(lessonId: String): LessonProgress? = runCatching {
        storage[key(lessonId)]
            ?.let { Adapters.lessonProgress.fromJson(it) }
            ?.toProgress(lessonId)
    }.getOrNull()

    override fun saveProgress(progress: LessonProgress) {
        storage[key(progress.lessonId)] = Adapters.lessonProgress.toJson(LessonProgressApiModel(progress))
    }

    override fun clearProgress(lessonId: String) {
        storage[key(lessonId)] = null
    }

    private fun key(lessonId: String) = stringPreferencesKey("$LESSON_PROGRESS$lessonId")

    private companion object {
        private const val LESSON_PROGRESS = "lesson_progress_"
    }
}
