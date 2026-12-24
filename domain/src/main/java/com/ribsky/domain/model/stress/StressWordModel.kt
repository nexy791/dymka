package com.ribsky.domain.model.stress

/** @param stress position of the stressed vowel in the word */
data class StressWordModel(
    val word: String,
    val stress: Int,
    val set: StressSet = StressSet.EXAM,
) {

    /** The saved words are one list, the prefix keeps these ones apart from the words of the tests. */
    val savedId get() = SAVED_PREFIX + word

    companion object {
        private const val SAVED_PREFIX = "stress_"

        fun isSavedId(id: String) = id.startsWith(SAVED_PREFIX)
    }
}
