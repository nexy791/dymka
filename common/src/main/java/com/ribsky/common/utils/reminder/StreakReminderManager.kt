package com.ribsky.common.utils.reminder

interface StreakReminderManager {

    /** Hides a reminder that is no longer true and sets the time of the next one. */
    fun update()
}
