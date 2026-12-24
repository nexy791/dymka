package com.ribsky.domain.usecase.lesson

import com.ribsky.domain.repository.FreeLessonRepository

interface FreeLessonInteractor {

    /** The user may still choose a Преміум lesson. */
    fun isAvailable(): Boolean

    /** The chosen lesson stays open for good, another one can not be chosen. */
    fun open(lessonId: String)
}

class FreeLessonInteractorImpl(
    private val freeLessonRepository: FreeLessonRepository,
) : FreeLessonInteractor {

    override fun isAvailable(): Boolean = freeLessonRepository.getLesson() == null

    override fun open(lessonId: String) {
        if (isAvailable()) freeLessonRepository.setLesson(lessonId)
    }
}
