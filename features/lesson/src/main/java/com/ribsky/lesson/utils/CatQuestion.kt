package com.ribsky.lesson.utils

object CatQuestion {

    // The server does not take a longer one: functions/index.js
    const val MAX_LENGTH = 1500

    /** The cat gets the right answer: without it the model solves the task itself and may be wrong. */
    fun create(task: String, answers: List<String>, correct: String): String = listOf(
        "Поясни, чому правильна саме ця відповідь.",
        "Завдання: $task",
        "Правильна відповідь: $correct",
        "Варіанти відповідей:",
        *answers.map { "- $it" }.toTypedArray()
    ).joinToString("\n").take(MAX_LENGTH)
}
