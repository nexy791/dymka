package com.ribsky.test.utils

import androidx.core.text.parseAsHtml
import com.ribsky.domain.model.word.BaseWordModel
import com.ribsky.navigation.features.BotNavigation

/** The wrong answers of a test, one for each word. The cat explains only the last of them. */
class Mistakes {

    private val mistakes = LinkedHashMap<String, BotNavigation.Mistake>()

    fun add(word: BaseWordModel, answer: BaseWordModel.PickModel) {
        val correctAnswer = word.translatedWords.find { it.correct } ?: return
        mistakes.remove(word.id)
        mistakes[word.id] = BotNavigation.Mistake(
            task = listOf(word.question, word.originalWord).map { it.toPlainText() }
                .filter { it.isNotBlank() }.joinToString(" — "),
            options = word.translatedWords.map { it.name.toPlainText() },
            picked = answer.name.toPlainText(),
            correct = correctAnswer.name.toPlainText()
        )
    }

    fun getReview(): BotNavigation.Review? = mistakes.values.toList().takeIf { it.isNotEmpty() }
        ?.let { BotNavigation.Review(it.takeLast(MAX_COUNT), count = it.size) }

    private fun String.toPlainText() = parseAsHtml().toString().trim()

    private companion object {
        // A test may go on without an end, a longer review nobody would read
        const val MAX_COUNT = 15
    }
}
