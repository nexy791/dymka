package com.ribsky.data.repository

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.ribsky.billing.manager.SubManager
import com.ribsky.common.utils.reminder.StreakReminderManager
import com.ribsky.common.utils.widget.StreakWidgetManager
import com.ribsky.core.storage.Storage
import com.ribsky.core.utils.DateUtils.Companion.getCurrentDayInMillis
import com.ribsky.domain.model.streak.StreakHistory
import com.ribsky.domain.repository.StreakRepository
import java.util.Calendar
import kotlin.math.roundToLong

class StreakRepositoryImpl(
    private val storage: Storage,
    private val streakWidgetManager: StreakWidgetManager,
    private val streakReminderManager: StreakReminderManager,
    private val subManager: SubManager,
) : StreakRepository {

    override fun isTodayStreak(): Boolean =
        getDaysSinceStreak() == 0L

    // Only reads: the widget may ask between setCurrentStreak and setStreakLastDay
    override fun getCurrentStreak(): Int =
        if (isAlive()) storage[PREF_STREAK] ?: 0 else 0

    override fun isFrozen(): Boolean = getMissedDays() > 0 && getCurrentStreak() > 0

    override fun getFreezesLeft(): Int {
        // The next day that can be missed is today, or tomorrow when today is done
        val nextDay = if (isTodayStreak()) 1 else 0
        val missedDays = if (isAlive()) getMissedDays().toInt() else 0
        return (getFreezesLimit() - getFrozenDays(nextDay).size - missedDays).coerceAtLeast(0)
    }

    override fun setTodayStreak() {
        if (!isTodayStreak()) {
            val streak = getCurrentStreak()
            val doneDays = getDoneDays() + getCurrentDayInMillis()
            val frozenDays = getAllFrozenDays()
            storage.edit {
                it[PREF_STREAK_TODAY] = getCurrentDayInMillis()
                it[PREF_STREAK] = streak + 1
                it[PREF_STREAK_DONE] = doneDays.joinToString(SEPARATOR)
                it[PREF_STREAK_FROZEN] = frozenDays.joinToString(SEPARATOR)
                it[PREF_REMINDER_TIME] = getMinutesOfDay()
            }
            onStreakChanged()
        }
    }

    override fun addRightAnswers(count: Int): Boolean {
        if (isTodayStreak()) return false
        val answers = count + getRightAnswers()
        storage.edit {
            it[PREF_RIGHT_ANSWERS_DAY] = getCurrentDayInMillis()
            it[PREF_RIGHT_ANSWERS] = answers
        }
        if (answers < StreakRepository.RIGHT_ANSWERS) return false
        setTodayStreak()
        return true
    }

    override fun getRightAnswers(): Int {
        val isToday = storage[PREF_RIGHT_ANSWERS_DAY] == getCurrentDayInMillis()
        return if (isToday) storage[PREF_RIGHT_ANSWERS] ?: 0 else 0
    }

    // A negative number of days means that the clock was set back
    private fun isAlive(): Boolean =
        getDaysSinceStreak() >= 0 &&
            getMissedDays() <= getFreezesLimit() - getFrozenDays(YESTERDAY).size

    override fun getFreezesLimit(): Int =
        if (subManager.isSub()) StreakRepository.PREMIUM_FREEZES else StreakRepository.FREEZES

    override fun takeFreeze(): Boolean {
        val shownDay = storage[PREF_STREAK_FREEZE_SHOWN] ?: 0
        if (!isFrozen() || getDaysSince(shownDay) == 0L) return false
        storage[PREF_STREAK_FREEZE_SHOWN] = getCurrentDayInMillis()
        return true
    }

    override fun getHistory(): StreakHistory = StreakHistory(
        done = getDoneDays().map { getDaysSince(it).toInt() }.toSet(),
        frozen = getAllFrozenDays().map { getDaysSince(it).toInt() }.toSet()
    )

    // The days of the last streak follow from its length, so they are known without the saved list too
    private fun getDoneDays(): List<Long> {
        val savedDays = readDays(PREF_STREAK_DONE)
        if (getStreakLastDay() == 0L) return savedDays
        val streak = (storage[PREF_STREAK] ?: 0).coerceIn(1, DAYS_IN_HISTORY)
        val frozenDays = readDays(PREF_STREAK_FROZEN).map { getDaysSince(it) }
        val streakDays = generateSequence(getDaysSinceStreak()) { it + 1 }
            .filter { it !in frozenDays }
            .take(streak)
            .map { getCurrentDayInMillis() - (it * MILLIS_IN_DAY).toLong() }
        return (savedDays + streakDays).distinctBy { getDaysSince(it) }
    }

    private fun getAllFrozenDays(): List<Long> =
        readDays(PREF_STREAK_FROZEN) + if (isFrozen()) getMissedDates() else emptyList()

    private fun readDays(key: Preferences.Key<String>): List<Long> =
        storage[key].orEmpty()
            .split(SEPARATOR)
            .mapNotNull { it.toLongOrNull() }
            .filter { getDaysSince(it) < DAYS_IN_HISTORY }

    // The whole days between the last done day and today
    private fun getMissedDays(): Long = (getDaysSinceStreak() - 1).coerceAtLeast(0)

    private fun getMissedDates(): List<Long> =
        (1..getMissedDays()).map { getCurrentDayInMillis() - (it * MILLIS_IN_DAY).toLong() }

    // Frozen days in the week that ends with the given day, counted from today
    private fun getFrozenDays(lastDay: Int = 0): List<Long> =
        readDays(PREF_STREAK_FROZEN).filter { getDaysSince(it) + lastDay < DAYS_IN_WEEK }

    private fun getDaysSinceStreak(): Long = getDaysSince(getStreakLastDay())

    // Rounded, because a day lasts 23 or 25 hours when the clocks change, and a trip shifts the midnight
    private fun getDaysSince(day: Long): Long =
        ((getCurrentDayInMillis() - day) / MILLIS_IN_DAY).roundToLong()

    override fun getStreakLastDay(): Long = storage[PREF_STREAK_TODAY] ?: 0

    override fun setCurrentStreak(streak: Int) {
        // A lost streak becomes zero here, its days stay in the calendar
        val doneDays = getDoneDays()
        storage.edit {
            it[PREF_STREAK_DONE] = doneDays.joinToString(SEPARATOR)
            it[PREF_STREAK] = streak
        }
    }

    override fun setStreakLastDay(streakLastDay: Long) {
        storage[PREF_STREAK_TODAY] = streakLastDay
        onStreakChanged()
    }

    private fun onStreakChanged() {
        streakWidgetManager.update()
        streakReminderManager.update()
    }

    // People learn at about the same time every day, but nobody needs a reminder at night
    override fun getReminderTime(): Int =
        (storage[PREF_REMINDER_TIME] ?: DEFAULT_REMINDER_TIME)
            .coerceIn(MIN_REMINDER_TIME, MAX_REMINDER_TIME)

    private fun getMinutesOfDay(): Int = Calendar.getInstance().let {
        it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE)
    }

    override fun getReminderOfferTime(): Long = storage[PREF_REMINDER_OFFER_TIME] ?: 0

    override fun setReminderOfferTime(time: Long) {
        storage[PREF_REMINDER_OFFER_TIME] = time
    }


    companion object {
        private const val MILLIS_IN_DAY = 86_400_000.0
        private val PREF_STREAK = intPreferencesKey("streak")
        private val PREF_STREAK_TODAY = longPreferencesKey("streak_today")

        // Only on this phone: after a new sign-in the freezes are full again
        private val PREF_STREAK_FROZEN = stringPreferencesKey("streak_frozen")
        private val PREF_STREAK_DONE = stringPreferencesKey("streak_done")
        private val PREF_STREAK_FREEZE_SHOWN = longPreferencesKey("streak_freeze_shown")
        private val PREF_RIGHT_ANSWERS = intPreferencesKey("right_answers")
        private val PREF_RIGHT_ANSWERS_DAY = longPreferencesKey("right_answers_day")
        private val PREF_REMINDER_TIME = intPreferencesKey("reminder_time")
        private val PREF_REMINDER_OFFER_TIME = longPreferencesKey("reminder_offer_time")

        // Minutes from midnight: 10:00, 19:00 and 20:00
        private const val MIN_REMINDER_TIME = 600
        private const val DEFAULT_REMINDER_TIME = 1140
        private const val MAX_REMINDER_TIME = 1200

        private const val SEPARATOR = ","
        private const val DAYS_IN_WEEK = 7
        private const val DAYS_IN_HISTORY = 366
        private const val YESTERDAY = -1
    }


}