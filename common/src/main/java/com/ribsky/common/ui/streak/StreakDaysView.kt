package com.ribsky.common.ui.streak

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import android.view.animation.OvershootInterpolator
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.google.android.material.color.MaterialColors
import com.ribsky.common.R
import com.ribsky.core.utils.DateUtils
import com.ribsky.core.utils.SizeUtils.Companion.px
import com.ribsky.domain.model.streak.StreakHistory
import java.util.Calendar
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * The days of the streak under the letters of the week: one week on the main screen, a month in the calendar and
 * the last seven days in the story of a freeze.
 */
class StreakDaysView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    private class Day(val number: Int, val daysAgo: Int)

    private var history = StreakHistory()

    /** Null is the empty place of a day from another month. */
    private var days: List<Day?> = emptyList()
    private var isMonth = false

    /** The days have their numbers. */
    private var isLarge = false
    private var letters = WEEKDAYS

    // The days that turn into ice on the screen, and how far they are
    private var freshFrozen = emptySet<Int>()
    private var freshShare = 1f

    private val doneColor = ContextCompat.getColor(context, R.color.streak)
    private val frozenColor = ContextCompat.getColor(context, R.color.frozen)
    private val emptyColor = ContextCompat.getColor(context, R.color.placeholder)
    private val textColor = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurface)

    // The yellow circle is the same in both themes, the number on it is always dark
    private val doneTextColor = ContextCompat.getColor(context, R.color.indigo)

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = ResourcesCompat.getFont(context, R.font.e_ukraine_medium)
    }
    private val snowflake = ContextCompat.getDrawable(context, R.drawable.ic_round_ac_unit_24)!!.mutate()
        .apply { setTint(ContextCompat.getColor(context, R.color.white)) }
    private val check = ContextCompat.getDrawable(context, R.drawable.ic_round_check_circle_24)!!.mutate()
        .apply { setTint(doneColor) }
    private val circle = RectF()

    fun showWeek(history: StreakHistory) {
        val monday = getToday().apply { add(Calendar.DAY_OF_YEAR, -getWeekday(this)) }
        show(history, getDays(monday, DAYS_IN_WEEK))
        contentDescription = getSummary("Цього тижня днів")
    }

    fun showMonth(history: StreakHistory, monthsAgo: Int) {
        val first = getMonth(monthsAgo)
        val empty = List<Day?>(getWeekday(first)) { null }
        val month = getDays(first, first.getActualMaximum(Calendar.DAY_OF_MONTH))
        show(history, empty + month, isMonth = true, isLarge = true)
        contentDescription = getSummary("Днів")
    }

    /** @param fresh the days that wait for [freeze] */
    fun showLast(history: StreakHistory, fresh: Set<Int>) {
        val first = getToday().apply { add(Calendar.DAY_OF_YEAR, 1 - DAYS_IN_WEEK) }
        letters = List(DAYS_IN_WEEK) { WEEKDAYS[(getWeekday(first) + it) % DAYS_IN_WEEK] }
        freshFrozen = fresh
        freshShare = 0f
        show(history, getDays(first, DAYS_IN_WEEK), isLarge = true)
        contentDescription = getSummary("За тиждень днів")
    }

    fun freeze() {
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = FREEZE_TIME
            interpolator = OvershootInterpolator()
            addUpdateListener {
                freshShare = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    fun getDoneCount(): Int = days.count { it != null && it.daysAgo in history.done }

    private fun getFrozenCount(): Int = days.count { it != null && it.daysAgo in history.frozen }

    private fun show(history: StreakHistory, days: List<Day?>, isMonth: Boolean = false, isLarge: Boolean = false) {
        this.history = history
        this.isMonth = isMonth
        this.isLarge = isLarge
        this.days = days
        requestLayout()
        invalidate()
    }

    private fun getSummary(period: String): String {
        val frozen = getFrozenCount()
        val freezes = if (frozen > 0) ", заморожених: $frozen" else ""
        return "$period із заняттями: ${getDoneCount()}$freezes"
    }

    private fun getDays(first: Calendar, count: Int): List<Day> {
        val day = first.clone() as Calendar
        return List(count) {
            Day(day.get(Calendar.DAY_OF_MONTH), DateUtils.getDaysAgo(day.timeInMillis))
                .also { day.add(Calendar.DAY_OF_YEAR, 1) }
        }
    }

    // Monday is the first
    private fun getWeekday(day: Calendar): Int = (day.get(Calendar.DAY_OF_WEEK) + 5) % DAYS_IN_WEEK

    private val textSize get() = getSp(if (isLarge) 14f else 10f)
    private val lettersHeight get() = textSize * if (isLarge) 2.2f else 1.6f
    private val columnWidth get() = (width - paddingLeft - paddingRight).toFloat() / DAYS_IN_WEEK
    private val dotSize
        get() = min(columnWidth - 2.px, if (isLarge) max(36.px.toFloat(), textSize * 2.2f) else 18.px.toFloat())
    private val rowHeight get() = if (isLarge) max(42.px.toFloat(), textSize * 2.5f) else 18.px.toFloat()

    // The calendar keeps its height, whatever the month is
    private val rows get() = if (isMonth) ROWS_IN_MONTH else 1

    private fun getSp(size: Float) =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, size, resources.displayMetrics)

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val height = lettersHeight + rowHeight * rows + paddingTop + paddingBottom
        setMeasuredDimension(
            getDefaultSize(suggestedMinimumWidth, widthMeasureSpec),
            resolveSize(height.roundToInt(), heightMeasureSpec)
        )
    }

    override fun onDraw(canvas: Canvas) {
        textPaint.textSize = textSize
        letters.forEachIndexed { index, letter ->
            canvas.drawLabel(letter, getX(index), paddingTop + lettersHeight / 2, textColor, LETTER_ALPHA)
        }
        days.forEachIndexed { index, day ->
            if (day == null) return@forEachIndexed
            val x = getX(index % DAYS_IN_WEEK)
            val y = paddingTop + lettersHeight + rowHeight * (index / DAYS_IN_WEEK + 0.5f)
            canvas.drawDay(day, x, y)
        }
    }

    private fun getX(column: Int) = paddingLeft + columnWidth * (column + 0.5f)

    private fun Canvas.drawDay(day: Day, x: Float, y: Float) {
        val radius = dotSize / 2
        circle.set(x - radius, y - radius, x + radius, y + radius)
        when {
            day.daysAgo in history.done && isLarge -> {
                drawDot(doneColor)
                drawLabel(day.number.toString(), x, y, doneTextColor)
            }

            day.daysAgo in history.done -> drawIcon(check, 1.15f)

            day.daysAgo in history.frozen -> {
                val share = if (day.daysAgo in freshFrozen) freshShare else 1f
                if (share < 1f) drawDot(emptyColor)
                circle.inset(radius * (1 - share), radius * (1 - share))
                drawDot(frozenColor)
                drawIcon(snowflake, 0.66f)
            }

            isLarge -> drawLabel(
                day.number.toString(), x, y, textColor, if (day.daysAgo < 0) FUTURE_ALPHA else FULL_ALPHA
            )

            else -> drawDot(emptyColor, isFilled = day.daysAgo > 0)
        }
        if (day.daysAgo == 0 && day.daysAgo !in history.done) drawDot(doneColor, isFilled = false)
    }

    private fun Canvas.drawDot(color: Int, isFilled: Boolean = true) {
        paint.color = color
        paint.style = if (isFilled) Paint.Style.FILL else Paint.Style.STROKE
        paint.strokeWidth = 2.px.toFloat()
        val inset = if (isFilled) 0f else 1.px.toFloat()
        drawCircle(circle.centerX(), circle.centerY(), circle.width() / 2 - inset, paint)
    }

    private fun Canvas.drawIcon(icon: Drawable, scale: Float) {
        val half = circle.width() / 2 * scale
        icon.setBounds(
            (circle.centerX() - half).roundToInt(), (circle.centerY() - half).roundToInt(),
            (circle.centerX() + half).roundToInt(), (circle.centerY() + half).roundToInt()
        )
        icon.draw(this)
    }

    private fun Canvas.drawLabel(text: String, x: Float, y: Float, color: Int, alpha: Int = FULL_ALPHA) {
        textPaint.color = color
        textPaint.alpha = alpha
        drawText(text, x, y - (textPaint.ascent() + textPaint.descent()) / 2, textPaint)
    }

    companion object {
        private val WEEKDAYS = listOf("П", "В", "С", "Ч", "П", "С", "Н")
        private const val DAYS_IN_WEEK = 7
        private const val ROWS_IN_MONTH = 6
        private const val FULL_ALPHA = 255
        private const val LETTER_ALPHA = 150
        private const val FUTURE_ALPHA = 90
        private const val FREEZE_TIME = 500L

        private fun getToday(): Calendar =
            Calendar.getInstance().apply { timeInMillis = DateUtils.getCurrentDayInMillis() }

        /** The first day of the month that was [monthsAgo] months before this one. */
        fun getMonth(monthsAgo: Int): Calendar = getToday().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, -monthsAgo)
        }
    }
}
