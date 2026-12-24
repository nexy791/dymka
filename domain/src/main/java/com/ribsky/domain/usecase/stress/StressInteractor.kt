package com.ribsky.domain.usecase.stress

import com.ribsky.domain.model.stress.StressWordModel
import com.ribsky.domain.repository.StressRepository

interface StressInteractor {

    fun getWords(): List<StressWordModel>

    /** Words for one round: the ones that are not learned yet come first. */
    fun getRound(size: Int): List<StressWordModel>

    /** A word is learned after a right answer and has to be learned again after a wrong one. */
    fun saveAnswer(word: StressWordModel, isCorrect: Boolean)

    fun getLearnedCount(): Int

    fun getTotalCount(): Int
}

class StressInteractorImpl(
    private val stressRepository: StressRepository,
) : StressInteractor {

    override fun getWords(): List<StressWordModel> = stressRepository.getWords()

    override fun getRound(size: Int): List<StressWordModel> {
        val learnedWords = stressRepository.getLearnedWords()
        return stressRepository.getWords().shuffled()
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

    // Words can leave the list in a new version of the app
    override fun getLearnedCount(): Int {
        val learnedWords = stressRepository.getLearnedWords()
        return stressRepository.getWords().count { it.word in learnedWords }
    }

    override fun getTotalCount(): Int = stressRepository.getWords().size
}
