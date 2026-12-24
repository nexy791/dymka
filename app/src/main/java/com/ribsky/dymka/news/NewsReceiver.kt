package com.ribsky.dymka.news

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationManagerCompat
import com.ribsky.core.utils.DateUtils
import com.ribsky.domain.usecase.notification.NotificationInteractor
import com.ribsky.dymka.R
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.Calendar
import kotlin.random.Random

/**
 * The news go only to those who have not opened the app today. The console cannot choose them without
 * the statistics, which many people do not allow. So the phone leaves the topics of the news when the app
 * is opened, and this receiver brings it back after midnight.
 */
class NewsReceiver : BroadcastReceiver(), KoinComponent {

    private val notificationInteractor: NotificationInteractor by inject()

    override fun onReceive(context: Context, intent: Intent) {
        // The system shows the messages itself, so the channel has to be there before the first one
        createChannel(context)
        if (notificationInteractor.updateNews()) returnTomorrow(context)
    }

    private fun createChannel(context: Context) =
        NotificationManagerCompat.from(context).createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(context.getString(R.string.news_channel_name))
                .setDescription(context.getString(R.string.news_channel_description))
                .build()
        )

    // The phones come back at different times, so they do not all ask Firebase in the same second.
    // Nobody waits for it, so the phone does not have to wake up
    private fun returnTomorrow(context: Context) {
        val time = Calendar.getInstance().apply {
            timeInMillis = DateUtils.getCurrentDayInMillis()
            add(Calendar.DAY_OF_YEAR, 1)
            add(Calendar.MINUTE, Random.nextInt(1, MAX_DELAY))
        }.timeInMillis
        (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).set(
            AlarmManager.RTC,
            time,
            PendingIntent.getBroadcast(
                context,
                0,
                Intent(context, NewsReceiver::class.java),
                PendingIntent.FLAG_IMMUTABLE
            )
        )
    }

    private companion object {
        // The same as default_notification_channel_id in the manifest
        const val CHANNEL_ID = "news"
        const val MAX_DELAY = 120
    }
}
