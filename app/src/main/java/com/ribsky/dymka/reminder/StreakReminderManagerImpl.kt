package com.ribsky.dymka.reminder

import android.content.Context
import android.content.Intent
import com.ribsky.common.utils.reminder.StreakReminderManager

class StreakReminderManagerImpl(
    private val context: Context,
) : StreakReminderManager {

    override fun update() =
        context.sendBroadcast(Intent(context, StreakReminderReceiver::class.java))
}
