package com.ribsky.settings.model

import com.ribsky.domain.model.news.NewsTopic

data class NotificationsModel(
    val isReminderOn: Boolean,
    /** Minutes from midnight. Null when the app picks the time itself. */
    val reminderTime: Int?,
    /** The news that the user wants to get. */
    val news: Set<NewsTopic>,
) {

    /** @param isAllowed false when the phone shows no notifications of the app at all */
    fun getText(isAllowed: Boolean): String {
        val count = if (isReminderOn) news.size + 1 else news.size
        return when {
            !isAllowed || count == 0 -> "Вимкнено"
            count == NewsTopic.entries.size + 1 -> "Увімкнено"
            else -> "Частково"
        }
    }

    companion object {

        fun formatTime(time: Int): String = "%02d:%02d".format(time / 60, time % 60)
    }
}
