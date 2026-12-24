package com.ribsky.test.ui.stress

import com.ribsky.domain.model.stress.StressWordModel

/**
 * Goes on until the words run out. A word with a mistake comes back a few words later, again and
 * again until the answer is right, but only the first answer brings a point.
 */
class StressRound(words: List<StressWordModel>) {

    private val queue = words.toMutableList()
    private val answered = mutableSetOf<StressWordModel>()
    private val mistakes = mutableSetOf<StressWordModel>()

    /** Different words, not the answers. */
    val answeredCount get() = answered.size
    val score get() = answered.size - mistakes.size
    val word: StressWordModel? get() = queue.firstOrNull()

    /** Returns true when it was the first answer for this word. */
    fun answer(isCorrect: Boolean): Boolean {
        val word = queue.removeAt(0)
        val isFirstAnswer = answered.add(word)
        if (!isCorrect) {
            mistakes += word
            queue.add(RETURN_AFTER.coerceAtMost(queue.size), word)
        }
        return isFirstAnswer
    }

    private companion object {
        const val RETURN_AFTER = 5
    }
}
