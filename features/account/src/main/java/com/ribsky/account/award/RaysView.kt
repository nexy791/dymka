package com.ribsky.account.award

import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** The light behind an earned medal, it turns slowly. */
class RaysView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rays = Path()

    private val motion = ObjectAnimator.ofFloat(this, ROTATION, 0f, 360f).apply {
        duration = TURN_TIME
        interpolator = LinearInterpolator()
        repeatCount = ObjectAnimator.INFINITE
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        motion.start()
    }

    override fun onDetachedFromWindow() {
        motion.cancel()
        super.onDetachedFromWindow()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val radius = min(w, h) / 2f
        if (radius == 0f) return
        rays.rewind()
        repeat(RAYS) { index ->
            rays.moveTo(w / 2f, h / 2f)
            listOf(index * 2, index * 2 + 1).forEach { edge ->
                val angle = PI * edge / RAYS
                rays.lineTo(w / 2f + radius * sin(angle).toFloat(), h / 2f - radius * cos(angle).toFloat())
            }
            rays.close()
        }
        paint.shader = RadialGradient(w / 2f, h / 2f, radius, RAY_COLOR, RAY_COLOR and 0xFFFFFF, Shader.TileMode.CLAMP)
    }

    override fun onDraw(canvas: Canvas) = canvas.drawPath(rays, paint)

    private companion object {
        const val RAYS = 12
        const val RAY_COLOR = 0xCCFFFFFF.toInt()
        const val TURN_TIME = 24_000L
    }
}
