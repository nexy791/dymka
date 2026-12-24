package com.ribsky.lesson.utils

import androidx.core.text.parseAsHtml
import com.ribsky.common.ui.textview.SelectableTextViewHelper.Companion.withoutPunctuation
import com.ribsky.domain.model.content.BaseContentModel.BaseContentType
import com.ribsky.navigation.features.BotNavigation

/** The wrong answers of a lesson. A task is repeated until it is right, so it may have several of them. */
class Mistakes {

    // The answers by the place of the task in the lesson
    private val answers = LinkedHashMap<Int, LinkedHashSet<String>>()

    fun add(taskIndex: Int, answer: String) {
        answers.getOrPut(taskIndex) { LinkedHashSet() }.add(answer.toPlainText().take(MAX_ANSWER))
    }

    fun getReview(content: List<BaseContentType?>): BotNavigation.Review? {
        val mistakes = answers.mapNotNull { (index, picked) ->
            val task = content.getOrNull(index) ?: return@mapNotNull null
            BotNavigation.Mistake(
                task = task.getQuestion(content.take(index)),
                options = task.options.map { it.toPlainText() },
                picked = picked.toList().takeLast(MAX_ANSWERS).joinToString("; "),
                correct = task.correctAnswer.toPlainText()
            )
        }
        if (mistakes.isEmpty()) return null
        val lesson = content.filterIsInstance<BaseContentType.Text>().joinToString("\n") { it.text.toPlainText() }
        return BotNavigation.Review(mistakes, lesson = lesson)
    }

    private fun BaseContentType.getQuestion(before: List<BaseContentType?>): String = when (this) {
        is BaseContentType.TranslateText -> text.first().originalText.toPlainText()
        is BaseContentType.TranslateChips -> text.first().originalText.toPlainText()
        is BaseContentType.TestPick -> text.first().originalText.toPlainText()
        // What to look for in the sentence says the message before it
        is BaseContentType.FindMistakes -> listOfNotNull(
            before.filterIsInstance<BaseContentType.Text>().lastOrNull()
                ?.text?.toPlainText()?.lines()?.lastOrNull { it.isNotBlank() },
            text.first().originalText.toPlainText()
        ).joinToString("\n")
        else -> ""
    }

    private val BaseContentType.options: List<String>
        get() = when (this) {
            is BaseContentType.TranslateChips -> text.first().chips
            is BaseContentType.TestPick -> text.first().translatedText.map { it.text }
            else -> emptyList()
        }

    private val BaseContentType.correctAnswer: String
        get() = when (this) {
            // The other answers are the same one in other words
            is BaseContentType.TranslateText -> answers.first()
            is BaseContentType.TranslateChips -> answers.joinToString()
            is BaseContentType.TestPick -> text.first().translatedText.filter { it.value }.joinToString { it.text }
            is BaseContentType.FindMistakes -> answers.joinToString { it.withoutPunctuation() }
            else -> ""
        }

    private fun String.toPlainText() = parseAsHtml().toString().trim()

    private companion object {
        const val MAX_ANSWERS = 5
        const val MAX_ANSWER = 300
    }
}
