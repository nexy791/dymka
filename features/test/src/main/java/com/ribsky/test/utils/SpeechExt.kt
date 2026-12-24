package com.ribsky.test.utils

import android.app.Activity
import androidx.core.text.parseAsHtml
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.speak
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.withSpokenStress
import com.ribsky.domain.model.word.BaseWordModel

fun Activity.speakResult(answer: BaseWordModel.PickModel, answers: List<BaseWordModel.PickModel>) = speak(
    if (answer.correct) "Правильно"
    else "Неправильно. Правильна відповідь: " +
            answers.filter { it.correct }.joinToString { it.name.parseAsHtml().withSpokenStress() }
)

fun Activity.speakQuestion(data: BaseWordModel) =
    speak("${data.question} ${data.originalWord}".parseAsHtml().withSpokenStress())
