package com.ribsky.settings.adapter.settings

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import androidx.core.view.children
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.R.attr.colorOutline
import com.google.android.material.R.attr.colorSurface
import com.google.android.material.color.MaterialColors
import com.ribsky.settings.R
import com.ribsky.settings.adapter.settings.holder.SettingsViewHolder

/** Draws one card behind the rows that stand together, and a line between them. */
class SettingsGroupDecoration(context: Context) : RecyclerView.ItemDecoration() {

    private val radius = context.resources.getDimension(R.dimen.settings_group_radius)
    private val stroke = context.resources.getDimension(R.dimen.settings_group_stroke)
    private val dividerStart = context.resources.getDimension(R.dimen.settings_divider_start)

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = MaterialColors.getColor(context, colorSurface, "SettingsGroupDecoration")
    }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = MaterialColors.getColor(context, colorOutline, "SettingsGroupDecoration")
        style = Paint.Style.STROKE
        strokeWidth = stroke
    }
    private val dividerPaint = Paint().apply {
        color = MaterialColors.compositeARGBWithAlpha(strokePaint.color, DIVIDER_ALPHA)
    }
    private val card = RectF()

    override fun onDraw(canvas: Canvas, parent: RecyclerView, state: RecyclerView.State) {
        var first: View? = null
        var last: View? = null
        for (child in parent.children) {
            val holder = parent.getChildViewHolder(child) as? SettingsViewHolder ?: continue
            if (first == null || holder.isFirst) first = child
            last = child
            if (holder.isLast) {
                drawCard(canvas, parent, first, last)
                first = null
                last = null
            }
        }
        // The end of this group is below the screen
        if (first != null && last != null) drawCard(canvas, parent, first, last)
    }

    private fun drawCard(canvas: Canvas, parent: RecyclerView, first: View, last: View) {
        val isStart = (parent.getChildViewHolder(first) as SettingsViewHolder).isFirst
        val isEnd = (parent.getChildViewHolder(last) as SettingsViewHolder).isLast
        card.set(
            first.left + stroke / 2,
            first.top + stroke / 2 - if (isStart) 0f else radius * 2,
            first.right - stroke / 2,
            last.bottom - stroke / 2 + if (isEnd) 0f else radius * 2
        )
        canvas.drawRoundRect(card, radius, radius, fillPaint)
        canvas.drawRoundRect(card, radius, radius, strokePaint)
        parent.children
            .filter { it.top >= first.top && it.bottom < last.bottom }
            .forEach { row ->
                val bottom = row.bottom.toFloat()
                canvas.drawRect(row.left + dividerStart, bottom - stroke / 2, card.right, bottom + stroke / 2, dividerPaint)
            }
    }

    private companion object {
        const val DIVIDER_ALPHA = 0x80
    }
}
