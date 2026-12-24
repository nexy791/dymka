package com.ribsky.dymka.reminder

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.utils.ext.ViewExt.Companion.formatDays
import com.ribsky.domain.model.streak.StreakReminder
import com.ribsky.domain.usecase.streak.StreakReminderInteractor
import com.ribsky.dymka.R
import com.ribsky.navigation.features.MainNavigation
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** Shows the daily reminder. Alarms do not survive a restart of the phone, so they are set again here. */
class StreakReminderReceiver : BroadcastReceiver(), KoinComponent {

    private val streakReminderInteractor: StreakReminderInteractor by inject()

    override fun onReceive(context: Context, intent: Intent) {
        val reminder = streakReminderInteractor.getReminder()
        when {
            reminder == null -> NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
            intent.action == ACTION_REMIND || intent.action == ACTION_REMIND_AGAIN -> show(context, reminder)
            intent.action == ACTION_LATER -> remindLater(context)
        }
        scheduleNext(context)
    }

    private fun remindLater(context: Context) {
        Analytics.logEvent(Analytics.Event.REMINDER_LATER)
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        val time = streakReminderInteractor.getLaterTime() ?: return
        setAlarm(context, time, ACTION_REMIND_AGAIN)
    }

    // Inexact: the time does not matter to the minute, and an exact alarm needs a permission
    private fun scheduleNext(context: Context) {
        val time = streakReminderInteractor.getNextTime() ?: return
        setAlarm(context, time, ACTION_REMIND)
    }

    private fun setAlarm(context: Context, time: Long, action: String) =
        (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            time,
            getBroadcast(context, action)
        )

    private fun getBroadcast(context: Context, action: String): PendingIntent = PendingIntent.getBroadcast(
        context,
        0,
        Intent(context, StreakReminderReceiver::class.java).setAction(action),
        PendingIntent.FLAG_IMMUTABLE
    )

    // Checked in isAllowed
    @SuppressLint("MissingPermission")
    private fun show(context: Context, reminder: StreakReminder) {
        val manager = NotificationManagerCompat.from(context)
        if (!isAllowed(context) || !manager.areNotificationsEnabled()) return
        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(context.getString(R.string.reminder_channel_name))
                .setDescription(context.getString(R.string.reminder_channel_description))
                .build()
        )
        val (title, text) = getTexts(reminder)
        manager.notify(
            NOTIFICATION_ID,
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(commonDrawable.ic_round_pets_24)
                .setColor(ContextCompat.getColor(context, com.ribsky.common.R.color.blue))
                .setContentTitle(title)
                .setContentText(text)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setContentIntent(getOpenIntent(context))
                .setAutoCancel(true)
                .addAction(0, "Почати урок", getLessonIntent(context))
                .addAction(0, "Нагадати за годину", getBroadcast(context, ACTION_LATER))
                .build()
        )
        Analytics.logEvent(Analytics.Event.REMINDER_SHOW)
    }

    private fun isAllowed(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

    private fun getTexts(reminder: StreakReminder): Pair<String, String> = when (reminder) {
        is StreakReminder.Waiting ->
            "Серія ${reminder.streak.formatDays()} чекає на тебе 🔥" to
                "Пройди урок або тест, і буде вже ${(reminder.streak + 1).formatDays()}"

        is StreakReminder.LastDay ->
            "Серія ${reminder.streak.formatDays()} згорить сьогодні ⏰" to
                "Пройди урок або тест до кінця дня, щоб зберегти її"

        StreakReminder.Lost ->
            "Почни нову серію ✨" to "Достатньо одного уроку або тесту"
    }

    // The same intent as the app icon sends, so an open app comes back instead of starting again
    private fun getOpenIntent(context: Context): PendingIntent? =
        context.packageManager.getLaunchIntentForPackage(context.packageName)?.let {
            it.setPackage(null)
            it.addFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            it.putExtra(Analytics.Event.REMINDER_OPEN.param, true)
            PendingIntent.getActivity(
                context,
                NOTIFICATION_ID,
                it,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
        }

    // Without the flag above: the app starts again and gets what it has to open
    private fun getLessonIntent(context: Context): PendingIntent? =
        context.packageManager.getLaunchIntentForPackage(context.packageName)?.let {
            it.putExtra(Analytics.Event.REMINDER_OPEN.param, true)
            it.putExtra(MainNavigation.Type.NEXT_LESSON.key, MainNavigation.Type.NEXT_LESSON.key)
            PendingIntent.getActivity(
                context,
                REQUEST_LESSON,
                it,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
        }

    companion object {
        const val NOTIFICATION_ID = 1

        private const val ACTION_REMIND = "com.ribsky.dymka.reminder.REMIND"
        private const val ACTION_REMIND_AGAIN = "com.ribsky.dymka.reminder.REMIND_AGAIN"
        private const val ACTION_LATER = "com.ribsky.dymka.reminder.LATER"
        private const val CHANNEL_ID = "streak_reminder"
        private const val REQUEST_LESSON = 2
    }
}
