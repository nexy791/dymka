package com.ribsky.common.ui.prem

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Shader
import android.util.AttributeSet
import android.view.animation.LinearInterpolator
import androidx.core.view.isGone
import com.google.android.material.chip.Chip
import com.ribsky.billing.BillingState
import com.ribsky.common.utils.ext.ViewExt.Companion.formatHours
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.ceil

/**
 * A label with the end of a discount.
 *
 * Every few seconds a light runs over it. It rests while nobody sees it, and the phone setting that
 * removes animations leaves only the running time.
 */
class DiscountChip @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) :
    Chip(context, attrs) {

    private val animator by lazy { createAnimator() }
    private val tick = Runnable { showTimeLeft() }
    private var endsAt: Long? = null

    // 0 and 1 are outside of the label
    private var shine = 0f
    private val shineMatrix = Matrix()
    private val shinePaint = Paint(Paint.ANTI_ALIAS_FLAG)

    fun show(state: BillingState?) {
        isGone = state == null || state is BillingState.NoDiscount
        when (state) {
            is BillingState.Discount -> text = "⏳ Знижка до ${state.date}"
            is BillingState.Infinite -> text = "\uD83C\uDF81 Знижка назавжди ∞"
            is BillingState.WelcomeDiscount -> showTimeLeft(state.endsAt)
            is BillingState.NoDiscount, null -> {}
        }
    }

    /** Counts the seconds down to [endsAt]. */
    fun showTimeLeft(endsAt: Long) {
        this.endsAt = endsAt
        showTimeLeft()
        // The digits have different widths, 0 is the widest: the label keeps its size
        val widest = text.replace(Regex("\\d"), "0")
        minWidth = ceil(paint.measureText(widest)).toInt() + totalPaddingLeft + totalPaddingRight
    }

    @SuppressLint("SetTextI18n")
    private fun showTimeLeft() {
        removeCallbacks(tick)
        val left = ((endsAt ?: return) - System.currentTimeMillis()).coerceAtLeast(0)
        val seconds = left / SECOND
        text = "⏳ Залишилось: " +
            String.format(Locale.ROOT, "%02d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60)
        // TalkBack does not need the seconds
        val hours = "Залишилось: ${((left + HOUR - 1) / HOUR).toInt().formatHours()}"
        if (contentDescription != hours) contentDescription = hours
        if (left > 0 && isShown) postDelayed(tick, left % SECOND + 1)
    }

    override fun onVisibilityAggregated(isVisible: Boolean) {
        super.onVisibilityAggregated(isVisible)
        if (isVisible) {
            showTimeLeft()
            if (!animator.isStarted) animator.start()
        } else {
            removeCallbacks(tick)
            animator.cancel()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val colors = intArrayOf(Color.TRANSPARENT, SHINE_COLOR, Color.TRANSPARENT)
        shinePaint.shader = LinearGradient(0f, 0f, h.toFloat(), 0f, colors, null, Shader.TileMode.CLAMP)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (shine <= 0f || shine >= 1f) return
        shineMatrix.setSkew(-0.4f, 0f)
        shineMatrix.postTranslate(shine * (width + 2 * height) - height, 0f)
        shinePaint.shader?.setLocalMatrix(shineMatrix)
        val radius = chipCornerRadius.coerceAtMost(height / 2f)
        canvas.drawRoundRect(0f, 0f, width.toFloat(), height.toFloat(), radius, radius, shinePaint)
    }

    // The light runs for a second and comes back after a rest
    private fun createAnimator() = ValueAnimator.ofFloat(0f, SHINE_PERIOD / 1000f).apply {
        startDelay = 500
        duration = SHINE_PERIOD
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener {
            val now = (it.animatedValue as Float).coerceAtMost(1f)
            if (now != shine) {
                shine = now
                invalidate()
            }
        }
    }

    private companion object {
        const val SHINE_PERIOD = 2600L
        const val SHINE_COLOR = 0xB3FFFFFF.toInt()
        val SECOND = TimeUnit.SECONDS.toMillis(1)
        val HOUR = TimeUnit.HOURS.toMillis(1)
    }
}
