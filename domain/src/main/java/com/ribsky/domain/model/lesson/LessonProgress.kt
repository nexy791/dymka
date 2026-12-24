package com.ribsky.domain.model.lesson

/** The place where a lesson was left. */
data class LessonProgress(
    val lessonId: String,
    /** The message the lesson goes on with. */
    val index: Int,
    /** The fingerprint of the lesson: in another text the same index would lead to a wrong place. */
    val version: String,
    val tasksLeft: Int,
    val stars: Int,
    val errorCount: Int,
    /** The wrong answers by the place of the task in the lesson. */
    val mistakes: Map<Int, List<String>>,
    /** The wrong answers of the task at [index]. */
    val taskErrors: Int,
)
