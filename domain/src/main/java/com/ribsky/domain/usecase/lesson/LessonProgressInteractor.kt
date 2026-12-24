package com.ribsky.domain.usecase.lesson

import com.ribsky.domain.model.lesson.LessonProgress
import com.ribsky.domain.repository.LessonProgressRepository

interface LessonProgressInteractor {

    /** Null when the lesson is finished, was not started or has another text now. */
    fun getProgress(lessonId: String, version: String): LessonProgress?

    fun saveProgress(progress: LessonProgress)

    fun clearProgress(lessonId: String)
}

class LessonProgressInteractorImpl(
    private val repository: LessonProgressRepository,
) : LessonProgressInteractor {

    override fun getProgress(lessonId: String, version: String): LessonProgress? =
        repository.getProgress(lessonId)?.takeIf { it.version == version }

    override fun saveProgress(progress: LessonProgress) = repository.saveProgress(progress)

    override fun clearProgress(lessonId: String) = repository.clearProgress(lessonId)
}
