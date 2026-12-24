package com.ribsky.settings.model

data class NotificationsModel(
    val isReminderOn: Boolean,
    /** Minutes from midnight. Null when the app picks the time itself. */
    val reminderTime: Int?,
    val isNewsOn: Boolean,
) {

    /** @param isAllowed false when the phone shows no notifications of the app at all */
    fun getReminderText(isAllowed: Boolean): String = when {
        !isReminderOn || !isAllowed -> "Вимкнено"
        reminderTime == null -> "Автоматично"
        else -> formatTime(reminderTime)
    }

    companion object {

        fun formatTime(time: Int): String = "%02d:%02d".format(time / 60, time % 60)
    }
}
