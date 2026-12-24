package com.ribsky.domain.usecase.score

import com.ribsky.domain.repository.ActiveRepository
import com.ribsky.domain.repository.StreakRepository

interface AddTestScoreUseCase {
    /** True when these answers have completed the day of the streak. */
    suspend fun invoke(count: Int): Boolean
}

class AddTestScoreUseCaseImpl(
    private val activeRepository: ActiveRepository,
    private val streakRepository: StreakRepository,
) : AddTestScoreUseCase {
    override suspend fun invoke(count: Int): Boolean {
        activeRepository.addTestScore(count)
        return streakRepository.addRightAnswers(count)
    }
}
