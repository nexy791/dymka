package com.ribsky.domain.repository

import com.ribsky.domain.model.streak.StreakHistory

interface StreakRepository {

    companion object {
        // Missed days in any 7 days that do not end the streak
        const val FREEZES = 1
        const val PREMIUM_FREEZES = 3

        // Right answers in a day that keep the streak
        const val RIGHT_ANSWERS = 10
    }

    fun isTodayStreak(): Boolean

    fun getCurrentStreak(): Int

    /** Days were missed, but the streak is still alive. */
    fun isFrozen(): Boolean

    /** How many more days can be missed now without losing the streak. */
    fun getFreezesLeft(): Int

    fun getFreezesLimit(): Int

    /** True once a day while the streak is frozen. */
    fun takeFreeze(): Boolean

    fun getHistory(): StreakHistory

    fun setTodayStreak()

    /** Counts the right answers of the day. True when these ones have completed the day of the streak. */
    fun addRightAnswers(count: Int): Boolean

    /** The right answers of today, zero in the morning. They are counted only until the day is done. */
    fun getRightAnswers(): Int

    fun getStreakLastDay(): Long

    fun setCurrentStreak(streak: Int)

    fun setStreakLastDay(streakLastDay: Long)

    /** Minutes from midnight, close to the time of the last finished lesson. */
    fun getReminderTime(): Int

    fun getReminderOfferTime(): Long

    fun setReminderOfferTime(time: Long)

}
