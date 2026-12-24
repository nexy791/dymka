package com.ribsky.domain.usecase.streak

import com.ribsky.domain.repository.StreakRepository

interface GetTodayAnswersUseCase {

    /** The right answers of today, not more than the day of the streak needs. */
    fun invoke(): Int
}

class GetTodayAnswersUseCaseImpl(
    private val streakRepository: StreakRepository,
) : GetTodayAnswersUseCase {

    override fun invoke(): Int =
        streakRepository.getRightAnswers().coerceAtMost(StreakRepository.RIGHT_ANSWERS)
}
