package com.ribsky.bot.helper.bot

import com.ribsky.navigation.features.BotNavigation

interface BotHelper {

    suspend fun getAnswer(
        question: String,
        isLesson: Boolean,
        callback: (answer: String) -> Unit,
        errorCallback: (error: String, ignoreError: Boolean) -> Unit,
    )

    /** Takes one answer of the day. When there are none left, fails with [LimitException]. */
    suspend fun explainMistakes(review: BotNavigation.Review): Result<Explanation>

    /** The cat has said it outside the chat, so it knows what the talk is about. */
    fun remember(talk: BotNavigation.Talk)

    /**
     * @param mistakes one for each mistake in the same order, null when there is nothing to say
     * @param advice what to repeat, null when the mistake was the only one
     */
    class Explanation(val mistakes: List<String?>, val advice: String?)

    class LimitException : Exception()
}
