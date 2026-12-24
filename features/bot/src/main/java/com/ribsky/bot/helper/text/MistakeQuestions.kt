package com.ribsky.bot.helper.text

import com.ribsky.bot.model.ChatModel
import com.ribsky.domain.model.mistake.MistakeModel
import com.ribsky.domain.model.mistake.MistakesModel

/** The cat offers to talk about the last mistakes, the questions are ready. */
fun MistakesModel.toOffer(): ChatModel.Offer {
    val place = if (source == MistakesModel.Source.TEST) "у тесті" else "в уроці"
    val what = if (mistakes.size == 1) "була помилка" else "були помилки"
    val newest = mistakes.asReversed().distinctBy { it.label }.take(MAX_QUESTIONS)
    return ChatModel.Offer(
        message = "Бачу, $place «$name» $what. Розберемо?",
        questions = newest.map { ChatModel.Question(it.label, it.toQuestion(), it.task) } +
            ChatModel.Question("Дай ще 3 приклади", newest.toExamplesQuestion())
    )
}

private val MistakeModel.label get() = "Чому «${correct.shorten(MAX_LABEL)}»?"

// The server takes a text of CatQuestion.MAX_LENGTH, the answers must not be cut off with the end of a long task
private fun MistakeModel.toQuestion() = listOf(
    "Поясни простими словами, чому правильна відповідь саме така і в чому моя помилка",
    "Правильна відповідь: ${correct.shorten(MAX_ANSWER)}",
    "Моя відповідь: ${picked.shorten(MAX_ANSWER)}",
    "Завдання: ${task.shorten(MAX_TASK)}"
).joinToString("\n")

private fun List<MistakeModel>.toExamplesQuestion() = listOf(
    "Дай ще 3 приклади на ті самі правила, що й у цих завданнях, і коротко поясни кожен",
    *map { "${it.task.shorten(MAX_ANSWER)} — ${it.correct.shorten(MAX_LABEL)}" }.toTypedArray()
).joinToString("\n")

private fun String.shorten(max: Int): String {
    val text = replace(Regex("\\s+"), " ")
    if (text.length <= max) return text
    return text.take(max).substringBeforeLast(' ').trimEnd(',', '.', ';', ':', '—', ' ') + "…"
}

private const val MAX_QUESTIONS = 3
private const val MAX_LABEL = 32
private const val MAX_ANSWER = 300
private const val MAX_TASK = 700
