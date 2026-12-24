package com.ribsky.share.widget

import android.content.ComponentName
import android.content.Context
import com.ribsky.common.utils.widget.WordWidgetManager

class WordWidgetManagerImpl(
    private val context: Context,
) : WordWidgetManager {

    private val widget = ComponentName(context, WordWidget::class.java)

    override fun update() {
        if (context.isWidgetAdded(widget)) context.sendBroadcast(WordWidget.getRefreshIntent(context))
    }

    override fun isAddAllowed(): Boolean = context.isWidgetAddAllowed(widget)

    override fun add() = context.addWidget(widget)
}
