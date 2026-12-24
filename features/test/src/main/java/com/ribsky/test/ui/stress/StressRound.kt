package com.ribsky.test.ui.stress

import com.ribsky.domain.model.stress.StressWordModel

/** A word with a mistake comes back until the answer is right, but only the first answer brings a point. */
class StressRound(words: List<StressWordModel>) {

    private val queue = ArrayDeque(words)
    private val mistakes = mutableSetOf<StressWordModel>()

    val size = words.size
    val doneCount get() = size - queue.size
    val score get() = doneCount - mistakes.count { it !in queue }
    val word: StressWordModel? get() = queue.firstOrNull()

    /** Returns true when it was the first answer for this word. */
    fun answer(isCorrect: Boolean): Boolean {
        val word = queue.removeFirst()
        val isFirstAnswer = word !in mistakes
        if (!isCorrect) {
            mistakes += word
            queue.addLast(word)
        }
        return isFirstAnswer
    }
}
