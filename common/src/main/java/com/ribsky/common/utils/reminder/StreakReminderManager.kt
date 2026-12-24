package com.ribsky.common.utils.reminder

interface StreakReminderManager {

    /** Hides a reminder that is no longer true and sets the time of the next one. */
    fun update()

    /** Its button has been pressed: the system hides a notification only after a tap on the text. */
    fun hide()
}
