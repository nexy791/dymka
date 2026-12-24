package com.ribsky.domain.model.lesson

data class NextLesson(
    val lesson: BaseLessonModel,
    val reason: Reason,
) {

    enum class Reason {
        /** Nothing has been learned yet. */
        FIRST,

        /** Opened, but not finished. */
        STARTED,
        NEXT,
    }
}
