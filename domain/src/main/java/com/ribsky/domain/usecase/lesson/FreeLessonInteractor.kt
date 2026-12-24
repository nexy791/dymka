package com.ribsky.domain.usecase.lesson

import com.ribsky.domain.model.lesson.BaseLessonModel
import com.ribsky.domain.repository.FreeLessonRepository
import com.ribsky.domain.repository.LessonRepository

interface FreeLessonInteractor {

    /** The user may still choose a Преміум lesson. */
    fun isAvailable(): Boolean

    /** The chosen lesson stays open for good, another one can not be chosen. */
    fun open(lessonId: String)

    /** The lesson that was chosen, null when there is none. */
    suspend fun getLesson(): BaseLessonModel?
}

class FreeLessonInteractorImpl(
    private val freeLessonRepository: FreeLessonRepository,
    private val lessonRepository: LessonRepository,
) : FreeLessonInteractor {

    override fun isAvailable(): Boolean = freeLessonRepository.getLesson() == null

    override fun open(lessonId: String) {
        if (isAvailable()) freeLessonRepository.setLesson(lessonId)
    }

    override suspend fun getLesson(): BaseLessonModel? = freeLessonRepository.getLesson()?.let { id ->
        lessonRepository.getLessons().firstOrNull { it.id == id }
    }
}
