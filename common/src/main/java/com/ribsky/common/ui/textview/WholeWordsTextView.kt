package com.ribsky.common.ui.textview

import android.content.Context
import android.text.TextPaint
import android.util.AttributeSet
import android.util.TypedValue
import com.google.android.material.textview.MaterialTextView

/** Makes the text a little smaller when its longest word does not fit in a line. */
class WholeWordsTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : MaterialTextView(context, attrs) {

    private val fullSize = textSize
    private var isFitting = false

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec) - compoundPaddingLeft - compoundPaddingRight
        if (width > 0) fitWords(width)
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }

    private fun fitWords(width: Int) {
        val fullPaint = TextPaint(paint).apply { textSize = fullSize }
        val longest = text.split(' ').maxOf { fullPaint.measureText(it) }
        val scale = if (longest > width) (width / longest * 0.98f).coerceAtLeast(MIN_SCALE) else 1f
        // The view is measured right now, it needs no other pass
        isFitting = true
        setTextSize(TypedValue.COMPLEX_UNIT_PX, fullSize * scale)
        isFitting = false
    }

    override fun requestLayout() {
        if (!isFitting) super.requestLayout()
    }

    private companion object {
        const val MIN_SCALE = 0.65f
    }
}
