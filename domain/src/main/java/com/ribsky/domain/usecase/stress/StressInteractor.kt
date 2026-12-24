package com.ribsky.domain.usecase.stress

import com.ribsky.domain.model.stress.StressSet
import com.ribsky.domain.model.stress.StressWordModel
import com.ribsky.domain.repository.StressRepository
import kotlinx.coroutines.withTimeoutOrNull

interface StressInteractor {

    /** The words of all the lists, the closed one too. */
    suspend fun getWords(): Result<List<StressWordModel>>

    /** The words of the lists that the user learns now. */
    suspend fun getChosenWords(isSub: Boolean): Result<List<StressWordModel>>

    /** Never empty: without the subscription the closed list gives way to the free one. */
    fun getSets(isSub: Boolean): Set<StressSet>

    fun setSets(sets: Set<StressSet>)

    fun getLearnedWords(): Set<String>

    /**
     * Words for one round: the ones that are not learned yet come first.
     *
     * @param isLearned only such words, null for all of them
     */
    fun getRound(words: List<StressWordModel>, size: Int, isLearned: Boolean? = null): List<StressWordModel>

    /** A word is learned after a right answer and has to be learned again after a wrong one. */
    fun saveAnswer(word: StressWordModel, isCorrect: Boolean)

    /** Of all the lists. */
    fun getLearnedCount(): Int

    /** All the words that are open to a user, zero while the words are not loaded. */
    suspend fun getTotalCount(isSub: Boolean): Int
}

class StressInteractorImpl(
    private val stressRepository: StressRepository,
) : StressInteractor {

    override suspend fun getWords(): Result<List<StressWordModel>> = stressRepository.getWords()

    override suspend fun getChosenWords(isSub: Boolean): Result<List<StressWordModel>> {
        val sets = getSets(isSub)
        return getWords().map { words -> words.filter { it.set in sets } }
    }

    override fun getSets(isSub: Boolean): Set<StressSet> =
        stressRepository.getSets().orEmpty()
            .filter { isSub || !it.hasPrem }.toSet()
            .ifEmpty { setOf(StressSet.EXAM) }

    override fun setSets(sets: Set<StressSet>) = stressRepository.setSets(sets)

    override fun getLearnedWords(): Set<String> = stressRepository.getLearnedWords()

    override fun getRound(words: List<StressWordModel>, size: Int, isLearned: Boolean?): List<StressWordModel> {
        val learnedWords = stressRepository.getLearnedWords()
        return words.shuffled()
            .filter { isLearned == null || it.word in learnedWords == isLearned }
            .sortedBy { it.word in learnedWords }
            .take(size)
            .shuffled()
    }

    override fun saveAnswer(word: StressWordModel, isCorrect: Boolean) {
        val learnedWords = stressRepository.getLearnedWords()
        stressRepository.setLearnedWords(
            if (isCorrect) learnedWords + word.word else learnedWords - word.word
        )
    }

    override fun getLearnedCount(): Int = stressRepository.getLearnedWords().size

    // The profile does not wait long for one number
    override suspend fun getTotalCount(isSub: Boolean): Int =
        withTimeoutOrNull(COUNT_TIMEOUT) { getWords().getOrNull() }.orEmpty().count { isSub || !it.set.hasPrem }

    private companion object {
        const val COUNT_TIMEOUT = 2_000L
    }
}
