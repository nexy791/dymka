package com.ribsky.data.repository

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import com.ribsky.common.utils.news.NewsManager
import com.ribsky.common.utils.reminder.StreakReminderManager
import com.ribsky.core.storage.Storage
import com.ribsky.core.utils.DateUtils.Companion.getCurrentDayInMillis
import com.ribsky.data.service.news.NewsService
import com.ribsky.domain.model.news.NewsTopic
import com.ribsky.domain.repository.NotificationRepository

class NotificationRepositoryImpl(
    // A file of its own: a sign-out clears the main one, but this is the choice of the phone
    private val notificationStorage: Storage,
    private val streakReminderManager: StreakReminderManager,
    private val newsManager: NewsManager,
    private val newsService: NewsService,
) : NotificationRepository {

    override fun isReminderOn(): Boolean = notificationStorage[PREF_REMINDER_ON] ?: true

    override fun setReminderOn(isOn: Boolean) {
        notificationStorage[PREF_REMINDER_ON] = isOn
        streakReminderManager.update()
    }

    override fun getReminderTime(): Int? = notificationStorage[PREF_REMINDER_TIME]

    override fun setReminderTime(time: Int?) {
        notificationStorage[PREF_REMINDER_TIME] = time
        streakReminderManager.update()
    }

    override fun isNewsOn(topic: NewsTopic): Boolean = notificationStorage[topic.preference] ?: true

    override fun setNewsOn(topic: NewsTopic, isOn: Boolean) {
        notificationStorage[topic.preference] = isOn
        newsManager.update()
    }

    override fun isOpenedToday(): Boolean =
        notificationStorage[PREF_OPENED_DAY] == getCurrentDayInMillis()

    override fun setOpenedToday() {
        notificationStorage[PREF_OPENED_DAY] = getCurrentDayInMillis()
        newsManager.update()
    }

    override fun setInNewsTopic(topic: NewsTopic, isIn: Boolean) = newsService.setInTopic(topic.key, isIn)

    private val NewsTopic.preference get() = booleanPreferencesKey("news_on_$key")

    private companion object {
        val PREF_REMINDER_ON = booleanPreferencesKey("reminder_on")

        // Minutes from midnight, nothing while the app picks the time itself
        val PREF_REMINDER_TIME = intPreferencesKey("reminder_time")
        val PREF_OPENED_DAY = longPreferencesKey("opened_day")
    }
}
