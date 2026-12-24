package com.ribsky.domain.usecase.streak

import com.ribsky.domain.model.streak.StreakReminder
import com.ribsky.domain.repository.NotificationRepository
import com.ribsky.domain.repository.StreakRepository
import java.util.Calendar

interface StreakReminderInteractor {

    /** Null when there is nothing to remind of. */
    fun getReminder(): StreakReminder?

    /** Null when no new reminder is needed. */
    fun getNextTime(): Long?

    /** In an hour. Null when the day is almost over. */
    fun getLaterTime(): Long?

    /** True at most once in 30 days. */
    fun takeOffer(): Boolean
}

class StreakReminderInteractorImpl(
    private val streakRepository: StreakRepository,
    private val notificationRepository: NotificationRepository,
) : StreakReminderInteractor {

    override fun getReminder(): StreakReminder? {
        if (!notificationRepository.isReminderOn()) return null
        // No day at all means that nobody is signed in or nothing is finished yet
        if (streakRepository.getStreakLastDay() == 0L || streakRepository.isTodayStreak()) return null
        val streak = streakRepository.getCurrentStreak()
        return when {
            streak == 0 -> StreakReminder.Lost
            streakRepository.getFreezesLeft() == 0 -> StreakReminder.LastDay(streak)
            else -> StreakReminder.Waiting(streak)
        }
    }

    // A lost streak is reminded of once, by the alarm that was set while the streak was alive
    override fun getNextTime(): Long? {
        if (!notificationRepository.isReminderOn() || streakRepository.getCurrentStreak() == 0) return null
        val time = Calendar.getInstance().apply {
            val minutes = notificationRepository.getReminderTime() ?: streakRepository.getReminderTime()
            set(Calendar.HOUR_OF_DAY, minutes / MINUTES_IN_HOUR)
            set(Calendar.MINUTE, minutes % MINUTES_IN_HOUR)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (streakRepository.isTodayStreak() || time.timeInMillis <= System.currentTimeMillis()) {
            time.add(Calendar.DAY_OF_YEAR, 1)
        }
        return time.timeInMillis
    }

    // After midnight the reminder would already be about another day
    override fun getLaterTime(): Long? {
        val now = System.currentTimeMillis()
        val lastTime = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, LAST_HOUR)
            set(Calendar.MINUTE, LAST_MINUTE)
        }.timeInMillis
        return (now + HOUR).coerceAtMost(lastTime).takeIf { it > now }
    }

    override fun takeOffer(): Boolean {
        val now = System.currentTimeMillis()
        if (now - streakRepository.getReminderOfferTime() < OFFER_PERIOD) return false
        streakRepository.setReminderOfferTime(now)
        return true
    }

    private companion object {
        const val MINUTES_IN_HOUR = 60
        const val HOUR = 60 * 60 * 1000L
        const val LAST_HOUR = 23
        const val LAST_MINUTE = 30
        const val OFFER_PERIOD = 30 * 24 * 60 * 60 * 1000L
    }
}
