package com.ribsky.lesson.utils

object CatQuestion {

    // The server does not take a longer one: functions/index.js
    const val MAX_LENGTH = 1500

    fun create(task: CharSequence, answers: List<String>): String = listOf(
        "Знайди правильну відповідь або правильні відповіді та поясни, чому саме так:<br>",
        "Запитання:<br>$task<br>",
        "Варіанти відповідей:",
        *answers.map { "- $it" }.toTypedArray()
    ).joinToString("<br>").take(MAX_LENGTH)
}
