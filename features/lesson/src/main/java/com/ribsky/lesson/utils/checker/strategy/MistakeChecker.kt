package com.ribsky.lesson.utils.checker.strategy

import com.ribsky.common.ui.textview.SelectableTextViewHelper.Companion.withoutPunctuation
import com.ribsky.lesson.utils.checker.strategy.base.Checker

class MistakeChecker(override val userAnswer: String, val answer: List<String>) : Checker {
    override fun checkAnswer(): Boolean {
        if (userAnswer.isEmpty()) return false
        // The picked word comes without the marks around it
        return userAnswer in answer.map { it.withoutPunctuation() }
    }
}
