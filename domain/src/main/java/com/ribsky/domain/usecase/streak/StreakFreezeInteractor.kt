package com.ribsky.domain.usecase.streak

import com.ribsky.domain.model.streak.StreakFreeze
import com.ribsky.domain.model.streak.StreakHistory
import com.ribsky.domain.repository.StreakRepository

interface StreakFreezeInteractor {

    fun isFrozen(): Boolean

    fun getFreezesLeft(): Int

    fun getFreezesLimit(): Int

    /** Null when no day was missed or it was already explained today. */
    fun takeFreeze(): StreakFreeze?

    fun getHistory(): StreakHistory

    /** How many right answers of [StreakRepository.RIGHT_ANSWERS] there are today. */
    fun getRightAnswers(): Int
}

class StreakFreezeInteractorImpl(
    private val streakRepository: StreakRepository,
) : StreakFreezeInteractor {

    override fun isFrozen(): Boolean = streakRepository.isFrozen()

    override fun getFreezesLeft(): Int = streakRepository.getFreezesLeft()

    override fun getFreezesLimit(): Int = streakRepository.getFreezesLimit()

    override fun takeFreeze(): StreakFreeze? {
        if (!streakRepository.takeFreeze()) return null
        val frozenDays = getHistory().frozen
        return StreakFreeze(
            streak = streakRepository.getCurrentStreak(),
            missedDays = generateSequence(1) { it + 1 }.takeWhile { it in frozenDays }.count(),
            freezesLeft = getFreezesLeft()
        )
    }

    override fun getHistory(): StreakHistory = streakRepository.getHistory()

    override fun getRightAnswers(): Int = streakRepository.getRightAnswers()
}
