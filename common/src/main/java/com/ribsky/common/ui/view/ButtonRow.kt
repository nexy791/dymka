package com.ribsky.common.ui.view

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import androidx.core.content.withStyledAttributes
import androidx.core.view.children
import androidx.core.view.isGone
import com.ribsky.common.R

/**
 * The buttons of a sheet, the main one is the last in the layout.
 *
 * They stand in a row on the right. If there is no room (a narrow screen, a big font), they go one under another
 * over the full width, the main one on top.
 * With `isFilled` the main one takes all the room that is left in the row.
 */
class ButtonRow @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : ViewGroup(context, attrs) {

    private val gap = resources.getDimensionPixelSize(R.dimen.button_row_gap)
    private val buttons get() = children.filterNot(View::isGone).toList()
    private var isStacked = false
    private var isFilled = false

    init {
        context.withStyledAttributes(attrs, R.styleable.ButtonRow) {
            isFilled = getBoolean(R.styleable.ButtonRow_isFilled, false)
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val any = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
        val buttons = buttons
        buttons.forEach { it.measure(any, any) }
        isStacked = buttons.sumOf { it.measuredWidth } + gap * (buttons.size - 1) > width
        if (isStacked) {
            val full = MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY)
            buttons.forEach { it.measure(full, any) }
        } else if (isFilled && buttons.isNotEmpty()) {
            val main = buttons.last()
            val left = width - buttons.dropLast(1).sumOf { it.measuredWidth + gap }
            main.measure(MeasureSpec.makeMeasureSpec(left, MeasureSpec.EXACTLY), any)
        }
        val height = if (isStacked) buttons.sumOf { it.measuredHeight } else buttons.maxOfOrNull { it.measuredHeight } ?: 0
        setMeasuredDimension(width, height)
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        if (isStacked) {
            var top = 0
            buttons.asReversed().forEach {
                it.layout(0, top, it.measuredWidth, top + it.measuredHeight)
                top += it.measuredHeight
            }
        } else {
            val isRtl = layoutDirection == View.LAYOUT_DIRECTION_RTL
            var end = 0
            buttons.asReversed().forEach {
                val left = if (isRtl) end else width - end - it.measuredWidth
                it.layout(left, 0, left + it.measuredWidth, it.measuredHeight)
                end += it.measuredWidth + gap
            }
        }
    }
}
