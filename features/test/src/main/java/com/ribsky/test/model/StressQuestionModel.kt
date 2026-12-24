package com.ribsky.test.model

import com.ribsky.domain.model.stress.StressWordModel

/** The word with the right and a wrong stress, each on its own side of the screen. */
class StressQuestionModel(
    val word: StressWordModel,
    val leftStress: Int,
    val rightStress: Int,
) {

    fun isCorrect(side: Side): Boolean = when (side) {
        Side.LEFT -> leftStress == word.stress
        Side.RIGHT -> rightStress == word.stress
    }

    enum class Side { LEFT, RIGHT }

    companion object {

        private const val VOWELS = "аеиіоуяюєї"

        /** The wrong stress is next to the right one: a distant syllable is too easy to reject. */
        fun create(word: StressWordModel): StressQuestionModel {
            val vowels = word.word.indices.filter { word.word[it] in VOWELS }
            val position = vowels.indexOf(word.stress)
            val wrongStress =
                listOfNotNull(vowels.getOrNull(position - 1), vowels.getOrNull(position + 1)).random()
            val (left, right) = listOf(word.stress, wrongStress).shuffled()
            return StressQuestionModel(word, left, right)
        }
    }
}
