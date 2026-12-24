package com.ribsky.domain.usecase.test

import com.ribsky.domain.model.test.TestAnswers
import com.ribsky.domain.repository.TestProgressRepository
import com.ribsky.domain.repository.TestTrialRepository

interface TestProgressInteractor {

    fun getAnswers(testId: String): TestAnswers

    fun addAnswer(testId: String, isCorrect: Boolean)

    /** The person has not chosen the closed test to try for free yet. */
    fun isTrialAvailable(): Boolean

    /** The questions of a closed test that the user can still answer without the subscription. */
    fun getTrialLeft(testId: String): Int

    /** The first answer chooses the test, another one can not be chosen. */
    fun addTrialAnswer(testId: String)

    companion object {
        const val TRIAL_SIZE = 15
    }
}

class TestProgressInteractorImpl(
    private val testProgressRepository: TestProgressRepository,
    private val testTrialRepository: TestTrialRepository,
) : TestProgressInteractor {

    override fun getAnswers(testId: String): TestAnswers = testProgressRepository.getAnswers(testId)

    override fun addAnswer(testId: String, isCorrect: Boolean) {
        val answers = getAnswers(testId)
        testProgressRepository.setAnswers(
            testId,
            TestAnswers(
                correct = answers.correct + if (isCorrect) 1 else 0,
                total = answers.total + 1
            )
        )
    }

    override fun isTrialAvailable(): Boolean = testTrialRepository.getTest() == null

    override fun getTrialLeft(testId: String): Int = when (testTrialRepository.getTest()) {
        null -> TestProgressInteractor.TRIAL_SIZE
        testId -> (TestProgressInteractor.TRIAL_SIZE - testTrialRepository.getUsedCount()).coerceAtLeast(0)
        else -> 0
    }

    override fun addTrialAnswer(testId: String) {
        if (getTrialLeft(testId) > 0) testTrialRepository.setTest(testId, testTrialRepository.getUsedCount() + 1)
    }
}
