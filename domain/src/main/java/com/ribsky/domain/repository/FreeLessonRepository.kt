package com.ribsky.domain.repository

/** The one Преміум lesson that every user may open for free. It belongs to the phone and not to an account. */
interface FreeLessonRepository {

    /** Null while nothing is chosen. */
    fun getLesson(): String?

    fun setLesson(id: String)
}
