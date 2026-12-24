package com.ribsky.share.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import java.util.Calendar

private const val ALARM_WINDOW = 10 * 60 * 1000L

/** Refreshes a widget after midnight. RTC does not wake the phone: the widget changes when the phone is used. */
internal fun Context.scheduleNextDay(refresh: PendingIntent) {
    val nextDay = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 1)
    }.timeInMillis
    getAlarmManager().setWindow(AlarmManager.RTC, nextDay, ALARM_WINDOW, refresh)
}

internal fun Context.cancelNextDay(refresh: PendingIntent) = getAlarmManager().cancel(refresh)

private fun Context.getAlarmManager() = getSystemService(Context.ALARM_SERVICE) as AlarmManager

/** The same intent as the app icon sends, so an open app comes back instead of starting again. */
internal fun Context.getOpenAppIntent(): PendingIntent? =
    packageManager.getLaunchIntentForPackage(packageName)?.let {
        it.setPackage(null)
        it.addFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        PendingIntent.getActivity(this, 0, it, PendingIntent.FLAG_IMMUTABLE)
    }

// The manager is null on devices without widgets
internal fun Context.isWidgetAdded(widget: ComponentName): Boolean =
    AppWidgetManager.getInstance(this)?.getAppWidgetIds(widget)?.isNotEmpty() == true

internal fun Context.isWidgetAddAllowed(widget: ComponentName): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
        AppWidgetManager.getInstance(this)?.isRequestPinAppWidgetSupported == true &&
        !isWidgetAdded(widget)

internal fun Context.addWidget(widget: ComponentName, extras: Bundle? = null) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    AppWidgetManager.getInstance(this)?.requestPinAppWidget(widget, extras, null)
}
