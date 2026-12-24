package com.ribsky.share.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import androidx.core.os.bundleOf
import com.ribsky.common.utils.widget.StreakWidgetManager

class StreakWidgetManagerImpl(
    private val context: Context,
) : StreakWidgetManager {

    private val widget = ComponentName(context, StreakWidget::class.java)

    // Null on devices without widgets
    private val appWidgetManager: AppWidgetManager?
        get() = AppWidgetManager.getInstance(context)

    override fun update() {
        if (isAdded()) context.sendBroadcast(StreakWidget.getRefreshIntent(context))
    }

    override fun isAddAllowed(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            appWidgetManager?.isRequestPinAppWidgetSupported == true &&
            !isAdded()

    override fun add(streak: Int, isToday: Boolean) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val preview = StreakWidget.createViews(context, streak, isToday)
        appWidgetManager?.requestPinAppWidget(
            widget,
            bundleOf(AppWidgetManager.EXTRA_APPWIDGET_PREVIEW to preview),
            null
        )
    }

    private fun isAdded(): Boolean =
        appWidgetManager?.getAppWidgetIds(widget)?.isNotEmpty() == true
}
