package com.ribsky.lesson.utils.checker.strategy

import com.ribsky.lesson.utils.checker.strategy.base.Checker

class TranslateChecker(override val userAnswer: String, val answer: List<String>) :
    Checker {
    override fun checkAnswer(): Boolean {
        if (userAnswer.isBlank()) return false
        return userAnswer.normalize() in answer.map { it.normalize() }
    }

    // Keyboards and lesson texts use different characters for the apostrophe
    private fun String.normalize(): String = trim().lowercase().replace(apostrophes, "'")

    private companion object {
        val apostrophes = Regex("[\u2019\u02BC\u2018\u0060\u00B4\u2032]")
    }
}
