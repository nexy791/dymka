package com.ribsky.domain.model.lesson

data class NextLesson(
    val lesson: BaseLessonModel,
    val reason: Reason,
    /** 0 when the lesson was not started or has no tasks ahead. */
    val tasksLeft: Int = 0,
) {

    enum class Reason {
        /** Nothing has been learned yet. */
        FIRST,

        /** Opened, but not finished. */
        STARTED,
        NEXT,
    }
}
