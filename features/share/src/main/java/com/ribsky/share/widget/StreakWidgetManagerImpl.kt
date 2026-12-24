package com.ribsky.share.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.core.os.bundleOf
import com.ribsky.common.utils.widget.StreakWidgetManager

class StreakWidgetManagerImpl(
    private val context: Context,
) : StreakWidgetManager {

    private val widget = ComponentName(context, StreakWidget::class.java)

    override fun update() {
        if (context.isWidgetAdded(widget)) context.sendBroadcast(StreakWidget.getRefreshIntent(context))
    }

    override fun isAddAllowed(): Boolean = context.isWidgetAddAllowed(widget)

    override fun add(streak: Int, isToday: Boolean) = context.addWidget(
        widget,
        bundleOf(
            AppWidgetManager.EXTRA_APPWIDGET_PREVIEW to StreakWidget.createViews(context, streak, isToday)
        )
    )
}
