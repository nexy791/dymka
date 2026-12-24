package com.ribsky.test.utils

import androidx.core.text.parseAsHtml
import com.ribsky.domain.model.word.BaseWordModel
import com.ribsky.navigation.features.BotNavigation

/** The wrong answers of a test, one for each word. The cat explains only the last of them. */
class Mistakes {

    private val mistakes = LinkedHashMap<String, BotNavigation.Mistake>()

    /** Null when the question has no right answer. */
    fun add(word: BaseWordModel, answer: BaseWordModel.PickModel): BotNavigation.Mistake? {
        val correctAnswer = word.translatedWords.find { it.correct } ?: return null
        val mistake = BotNavigation.Mistake(
            task = listOf(word.question, word.originalWord).map { it.toPlainText() }
                .filter { it.isNotBlank() }.joinToString(" — ") + word.originalWord.getUnderlined(),
            options = word.translatedWords.map { it.name.toPlainText() },
            picked = answer.name.toPlainText(),
            correct = correctAnswer.name.toPlainText(),
            wordId = word.id
        )
        mistakes.remove(word.id)
        mistakes[word.id] = mistake
        return mistake
    }

    fun getReview(): BotNavigation.Review? = mistakes.values.toList().takeIf { it.isNotEmpty() }
        ?.let { BotNavigation.Review(it.takeLast(MAX_COUNT), count = it.size) }

    private fun String.toPlainText() = parseAsHtml().toString().trim()

    // The question is about this part of the sentence, and a plain text has no lines
    private fun String.getUnderlined(): String = UNDERLINED.findAll(this)
        .joinToString { it.groupValues[1].toPlainText() }
        .let { if (it.isEmpty()) "" else " (підкреслено: $it)" }

    private companion object {
        // A test may go on without an end, a longer review nobody would read
        const val MAX_COUNT = 15

        val UNDERLINED = Regex("<u>(.+?)</u>")
    }
}
