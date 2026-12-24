package com.ribsky.share.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.SizeF
import android.widget.RemoteViews
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.utils.ext.ViewExt.Companion.formatDays
import com.ribsky.domain.usecase.streak.GetCurrentStreakUseCase
import com.ribsky.domain.usecase.streak.IsTodayStreakUseCase
import com.ribsky.domain.usecase.streak.StreakFreezeInteractor
import com.ribsky.share.R
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.Calendar

class StreakWidget : AppWidgetProvider(), KoinComponent {

    private val getCurrentStreakUseCase: GetCurrentStreakUseCase by inject()
    private val isTodayStreakUseCase: IsTodayStreakUseCase by inject()
    private val streakFreezeInteractor: StreakFreezeInteractor by inject()

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_REFRESH) {
            refresh(context, AppWidgetManager.getInstance(context))
        } else {
            super.onReceive(context, intent)
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) = refresh(context, appWidgetManager)

    override fun onDisabled(context: Context) {
        getAlarmManager(context).cancel(getAlarmIntent(context))
    }

    private fun refresh(context: Context, appWidgetManager: AppWidgetManager) {
        val ids = appWidgetManager.getAppWidgetIds(ComponentName(context, StreakWidget::class.java))
        if (ids.isEmpty()) return
        appWidgetManager.updateAppWidget(
            ids,
            createViews(
                context,
                getCurrentStreakUseCase.invoke(),
                isTodayStreakUseCase.invoke(),
                streakFreezeInteractor.isFrozen()
            )
        )
        scheduleNextDay(context)
    }

    // "Done today" is over at midnight. RTC does not wake the phone: the widget changes when the phone is used
    private fun scheduleNextDay(context: Context) {
        val nextDay = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 1)
        }.timeInMillis
        getAlarmManager(context).setWindow(
            AlarmManager.RTC, nextDay, ALARM_WINDOW, getAlarmIntent(context)
        )
    }

    private fun getAlarmManager(context: Context) =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    private fun getAlarmIntent(context: Context) = PendingIntent.getBroadcast(
        context, 0, getRefreshIntent(context), PendingIntent.FLAG_IMMUTABLE
    )

    companion object {

        private const val ACTION_REFRESH = "com.ribsky.share.widget.REFRESH"
        private const val ALARM_WINDOW = 10 * 60 * 1000L

        fun getRefreshIntent(context: Context): Intent =
            Intent(context, StreakWidget::class.java).setAction(ACTION_REFRESH)

        fun createViews(
            context: Context,
            streak: Int,
            isToday: Boolean,
            isFrozen: Boolean = false,
        ): RemoteViews {
            val views = createViews(context, R.layout.widget_streak, streak, isToday, isFrozen)
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return views
            val wideViews = createViews(context, R.layout.widget_streak_wide, streak, isToday, isFrozen)
            return RemoteViews(mapOf(SizeF(110f, 110f) to views, SizeF(220f, 110f) to wideViews))
        }

        private fun createViews(
            context: Context,
            layout: Int,
            streak: Int,
            isToday: Boolean,
            isFrozen: Boolean,
        ) =
            RemoteViews(context.packageName, layout).apply {
                val background =
                    if (isToday) R.drawable.widget_streak_done else R.drawable.widget_streak_waiting
                val cat = when {
                    isToday -> commonDrawable.cat_fire
                    streak > 0 -> commonDrawable.cat_time
                    else -> commonDrawable.cat_book
                }
                val status = when {
                    isToday -> "Сьогодні виконано ✅"
                    isFrozen -> "Серію заморожено ❄️"
                    streak > 0 -> "Не втрать серію ⏰"
                    else -> "Почни нову серію ✨"
                }
                setInt(android.R.id.background, "setBackgroundResource", background)
                setImageViewResource(R.id.iv_cat, cat)
                setTextViewText(R.id.tv_count, streak.toString())
                setTextViewText(R.id.tv_days, "${streak.formatDays().substringAfter(' ')}\nпоспіль")
                setTextViewText(R.id.tv_status, status)
                setOnClickPendingIntent(android.R.id.background, getOpenIntent(context))
            }

        // The same intent as the app icon sends, so an open app comes back instead of starting again
        private fun getOpenIntent(context: Context): PendingIntent? =
            context.packageManager.getLaunchIntentForPackage(context.packageName)?.let {
                it.setPackage(null)
                it.addFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_IMMUTABLE)
            }
    }
}
