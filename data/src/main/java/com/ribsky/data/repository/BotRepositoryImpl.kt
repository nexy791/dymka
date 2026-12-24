package com.ribsky.data.repository

import android.content.SharedPreferences
import androidx.core.content.edit
import com.ribsky.billing.manager.SubManager
import com.ribsky.core.utils.DateUtils.Companion.getCurrentDayInMillis
import com.ribsky.domain.repository.BotRepository
import java.util.TimeZone

class BotRepositoryImpl(
    private val sharedPreferences: SharedPreferences,
    private val subManager: SubManager,
) : BotRepository {

    // The server starts a new day at midnight in Kyiv too. Old phones do not know the name "Europe/Kyiv"
    private val today: Long get() = getCurrentDayInMillis(TimeZone.getTimeZone("Europe/Kiev"))

    // Read every time: after a sign-out the next user must not get the answers of the last one
    private val dailyAnswers: Int
        get() = if (sharedPreferences.getLong(KEY_LAST_UPDATE_DAY, 0) == today) {
            sharedPreferences.getInt(KEY_DAILY_ANSWERS, 0)
        } else {
            0
        }

    override fun getTotalAnswers(): Int = sharedPreferences.getInt(KEY_TOTAL_ANSWERS, 0)

    override fun getAvailableAnswers(): Int {
        val dailyAnswers = dailyAnswers
        val limit = when {
            subManager.isSub() -> MAX_PREMIUM_ANSWERS
            // All the answers were today, so it is the first day with the bot
            getTotalAnswers() == dailyAnswers -> MAX_FIRST_DAY_ANSWERS
            else -> MAX_REGULAR_ANSWERS
        }
        // After the end of a subscription more answers may be used than the free limit has
        return (limit - dailyAnswers).coerceAtLeast(0)
    }

    override fun incrementAnswers() {
        val totalAnswers = getTotalAnswers() + 1
        val dailyAnswers = dailyAnswers + 1
        sharedPreferences.edit {
            putInt(KEY_TOTAL_ANSWERS, totalAnswers)
            putInt(KEY_DAILY_ANSWERS, dailyAnswers)
            putLong(KEY_LAST_UPDATE_DAY, today)
        }
    }

    override fun setDefaultTotalAnswers(defaultTotalAnswers: Int) {
        sharedPreferences.edit { putInt(KEY_TOTAL_ANSWERS, defaultTotalAnswers) }
    }

    override fun canBotAnswer(): Boolean {
        val availableAnswers = getAvailableAnswers()
        return availableAnswers > 0
    }

    companion object {
        // Answers a day, the server has the same limits: functions/index.js
        const val MAX_FIRST_DAY_ANSWERS = 20
        const val MAX_REGULAR_ANSWERS = 5
        const val MAX_PREMIUM_ANSWERS = 500

        const val KEY_TOTAL_ANSWERS = "total_answers"
        const val KEY_DAILY_ANSWERS = "daily_answers"
        const val KEY_LAST_UPDATE_DAY = "last_update_day"
    }
}
