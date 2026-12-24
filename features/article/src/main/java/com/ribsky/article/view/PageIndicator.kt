package com.ribsky.article.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.core.utils.SizeUtils.Companion.px
import kotlin.math.max
import kotlin.math.min

/** Draws a ring for every page. The filled dot stretches to the next ring on a swipe. */
class PageIndicator @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    private val cellSize = 24.px
    private val touchHeight = 32.px
    private val dotRadius = 8.px.toFloat()
    private val ringWidth = 3.px.toFloat()

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private val ringPaint = Paint(fillPaint).apply { style = Paint.Style.STROKE }

    /** The pages that the pager does not have yet: the closed slides of a Premium article. */
    var closedCount = 0
        set(value) {
            field = value
            updateCount()
        }

    private var pager: ViewPager2? = null
    private var count = 0
    private var position = 0f
    private var touchX = 0f

    private val isRtl get() = layoutDirection == LAYOUT_DIRECTION_RTL

    init {
        onTap {
            pager?.currentItem = (touchX / width * count).toInt().coerceIn(0, count - 1 - closedCount)
        }
        // A click without a touch has no position: keyboard and TalkBack use the pager itself
        isFocusable = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    /** The adapter must be set before this call. */
    fun attachTo(pager: ViewPager2) {
        this.pager = pager
        pager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageScrolled(page: Int, offset: Float, offsetPixels: Int) {
                position = page + offset
                invalidate()
            }
        })
        pager.adapter!!.registerAdapterDataObserver(object : RecyclerView.AdapterDataObserver() {
            override fun onChanged() = updateCount()
        })
        updateCount()
    }

    private fun updateCount() {
        count = pager?.adapter?.itemCount?.let { if (it > 0) it + closedCount else 0 } ?: 0
        requestLayout()
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(
            resolveSize(count * cellSize, widthMeasureSpec),
            resolveSize(touchHeight, heightMeasureSpec)
        )
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        touchX = if (isRtl) width - event.x else event.x
        return super.onTouchEvent(event)
    }

    override fun onDraw(canvas: Canvas) {
        if (count == 0) return
        if (isRtl) canvas.scale(-1f, 1f, width / 2f, 0f)

        // The dots get smaller when they do not fit
        val cell = width.toFloat() / count
        val scale = cell / cellSize
        val radius = dotRadius * scale
        val centerY = height / 2f

        ringPaint.strokeWidth = ringWidth * scale
        repeat(count) {
            canvas.drawCircle(
                cell * (it + 0.5f),
                centerY,
                radius - ringPaint.strokeWidth / 2,
                ringPaint
            )
        }

        // The front edge moves in the first half of the swipe, the back edge in the second one
        val page = position.toInt()
        val offset = position - page
        val back = cell * (page + 0.5f + max(0f, offset * 2 - 1))
        val front = cell * (page + 0.5f + min(1f, offset * 2))
        canvas.drawRoundRect(
            back - radius,
            centerY - radius,
            front + radius,
            centerY + radius,
            radius,
            radius,
            fillPaint
        )
    }
}
