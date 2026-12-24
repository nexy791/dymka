package com.ribsky.lesson.adapter.chat.view

import android.annotation.SuppressLint
import android.content.Context
import android.text.TextPaint
import android.util.TypedValue
import com.google.android.material.chip.Chip
import com.ribsky.common.utils.theme.ChatTextSize.getChatTextSize
import com.ribsky.core.utils.SizeUtils.Companion.px
import kotlin.math.abs

/** A chip has only one line, so a long text gets smaller instead of losing its end. */
@SuppressLint("ViewConstructor")
class FitChip(context: Context) : Chip(context) {

    private val fullTextSize = context.getChatTextSize()

    init {
        setTextSize(TypedValue.COMPLEX_UNIT_PX, fullTextSize)
        chipMinHeight = maxOf(chipMinHeight, fullTextSize * LINE_HEIGHT + 12.px)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        if (MeasureSpec.getMode(widthMeasureSpec) != MeasureSpec.UNSPECIFIED) fitText(MeasureSpec.getSize(widthMeasureSpec))
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }

    private fun fitText(width: Int) {
        val textWidth = TextPaint(paint).apply { textSize = fullTextSize }.measureText(text.toString())
        val space = width - chipStartPadding - textStartPadding - textEndPadding - chipEndPadding
        val size = if (textWidth > space && space > 0) fullTextSize * space / textWidth else fullTextSize
        // Every change asks for one more layout
        if (abs(size - textSize) > 0.5f) setTextSize(TypedValue.COMPLEX_UNIT_PX, size)
    }

    private companion object {
        const val LINE_HEIGHT = 1.25f
    }
}
