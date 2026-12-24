package com.ribsky.lesson.utils

import com.ribsky.common.ui.textview.SelectableTextViewHelper.Companion.withoutPunctuation
import com.ribsky.domain.model.content.BaseContentModel.BaseContentType
import kotlin.math.roundToInt

private const val LETTERS_PER_MINUTE = 1000f
private const val TASKS_PER_MINUTE = 4f

internal val BaseContentType.isTask: Boolean
    get() = this !is BaseContentType.Text && this !is BaseContentType.Image

internal val BaseContentType.question: String
    get() = when (this) {
        is BaseContentType.Text -> text
        is BaseContentType.TranslateText -> text.first().originalText
        is BaseContentType.TranslateChips -> text.first().originalText
        is BaseContentType.TestPick -> text.first().originalText
        is BaseContentType.FindMistakes -> text.first().originalText
        else -> ""
    }

internal val BaseContentType.options: List<String>
    get() = when (this) {
        is BaseContentType.TranslateChips -> text.first().chips
        is BaseContentType.TestPick -> text.first().translatedText.map { it.text }
        else -> emptyList()
    }

internal val BaseContentType.correctAnswer: String
    get() = when (this) {
        // The other answers are the same one in other words
        is BaseContentType.TranslateText -> answers.first()
        is BaseContentType.TranslateChips -> answers.joinToString()
        is BaseContentType.TestPick -> text.first().translatedText.filter { it.value }.joinToString { it.text }
        is BaseContentType.FindMistakes -> answers.joinToString { it.withoutPunctuation() }
        else -> ""
    }

/** Another one after any change of the lesson. The options are shuffled at every start, so their order does not count. */
internal fun List<BaseContentType?>.getVersion(): String = joinToString("\n") { item ->
    listOfNotNull(
        item?.type,
        item?.question,
        (item as? BaseContentType.Text)?.action,
        (item as? BaseContentType.Image)?.url,
        item?.options?.sorted(),
        item?.answers?.sorted() ?: item?.correctAnswer?.split(", ")?.sorted(),
    ).toString()
}.let { "$size-${it.hashCode()}" }

internal fun List<BaseContentType?>.countTasks(from: Int): Int = drop(from).count { it?.isTask == true }

/** How long it takes to read the messages and to answer the tasks from this place on. */
internal fun List<BaseContentType?>.countMinutes(from: Int): Int {
    val letters = drop(from).sumOf { it?.question?.length ?: 0 }
    return (letters / LETTERS_PER_MINUTE + countTasks(from) / TASKS_PER_MINUTE).roundToInt().coerceAtLeast(1)
}
