package com.ribsky.data.model

import com.ribsky.domain.model.lesson.LessonProgress
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LessonProgressApiModel(
    @Json(name = "index") val index: Int,
    @Json(name = "version") val version: String,
    @Json(name = "tasks_left") val tasksLeft: Int,
    @Json(name = "stars") val stars: Int,
    @Json(name = "error_count") val errorCount: Int,
    @Json(name = "mistakes") val mistakes: Map<Int, List<String>> = emptyMap(),
    @Json(name = "task_errors") val taskErrors: Int = 0,
) {

    constructor(progress: LessonProgress) : this(
        index = progress.index,
        version = progress.version,
        tasksLeft = progress.tasksLeft,
        stars = progress.stars,
        errorCount = progress.errorCount,
        mistakes = progress.mistakes,
        taskErrors = progress.taskErrors,
    )

    fun toProgress(lessonId: String) = LessonProgress(
        lessonId = lessonId,
        index = index,
        version = version,
        tasksLeft = tasksLeft,
        stars = stars,
        errorCount = errorCount,
        mistakes = mistakes,
        taskErrors = taskErrors,
    )
}
