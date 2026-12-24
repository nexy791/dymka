package com.ribsky.domain.repository

import com.ribsky.domain.model.lesson.LessonProgress

/** Every lesson keeps its own place. A sign-out clears them all. */
interface LessonProgressRepository {

    fun getProgress(lessonId: String): LessonProgress?

    fun saveProgress(progress: LessonProgress)

    fun clearProgress(lessonId: String)
}
