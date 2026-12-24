package com.ribsky.common.ui.chat

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import com.ribsky.core.utils.SizeUtils.Companion.px
import kotlin.math.abs

/** Three dots that fade in turn while the cat writes a message. */
class TypingDots @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    private val dotRadius = 3.px.toFloat()
    private val dotStep = 9.px.toFloat()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF63B3F3.toInt() }

    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 1200
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener { invalidate() }
    }

    // Also called when the view is detached or the app goes to the background
    override fun onVisibilityAggregated(isVisible: Boolean) {
        super.onVisibilityAggregated(isVisible)
        if (isVisible) animator.start() else animator.cancel()
    }

    override fun onDraw(canvas: Canvas) {
        repeat(3) {
            // Every dot is 0.2 of a cycle behind the previous one
            val phase = (animator.animatedFraction + 1 - it * 0.2f) % 1
            val brightness = abs(phase * 2 - 1)
            paint.alpha = (255 * (0.2f + 0.8f * brightness)).toInt()
            canvas.drawCircle(width / 2f + dotStep * (it - 1), height / 2f, dotRadius, paint)
        }
    }
}
