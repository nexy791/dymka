package com.ribsky.bot.helper.text

import com.ribsky.navigation.features.BotNavigation

val BotNavigation.Review.intro: String
    get() = when {
        mistakes.size < count ->
            "Помилок набралося $count, тож розберімо останні ${mistakes.size}. Читаю відповіді, це займе до хвилини ⏳"
        mistakes.size == 1 -> "Розберімо твою помилку! Читаю відповідь, це займе до хвилини ⏳"
        else -> "Розберімо твої помилки! Читаю відповіді, це займе до хвилини ⏳"
    }

/** The mistake itself is from the test, only the [explanation] is written by the model. */
fun BotNavigation.Mistake.toHtml(number: Int, explanation: String?): String = listOf(
    "<b>$number. ${task.escapeHtml()}</b>",
    "Твоя відповідь: ${picked.escapeHtml()}<br>Правильна відповідь: <b>${correct.escapeHtml()}</b>",
    explanation?.markdownToHtml() ?: "Тут мені бракує слів, краще спитай про це вчителя"
).joinToString("<br><br>")

fun String.toAdviceHtml(): String = "<b>Що повторити</b><br><br>${markdownToHtml()}"
