package com.ribsky.account.award

import android.content.Context
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.withRotation
import com.ribsky.common.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** A medal with ribbons. A closed one is grey, and a ring around it shows how much is done. */
class AwardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    private var look = AwardLook.FIRST_LESSON
    private var group = AwardGroupLook.LESSONS
    private var isEarned = false
    private var share = 0f

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = ResourcesCompat.getFont(context, R.font.e_ukraine_bold)
        color = ContextCompat.getColor(context, R.color.indigo)
    }
    private val greyPaint = Paint().apply {
        colorFilter = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) })
        alpha = GREY_ALPHA
    }
    private val closedColor = ContextCompat.getColor(context, R.color.field)
    private val trackColor = ContextCompat.getColor(context, R.color.track)

    private val medal = Path()
    private val ribbon = Path()
    private val ring = RectF()

    /** @param share how much of a closed one is done, from 0 to 1 */
    fun show(look: AwardLook, isEarned: Boolean, share: Float) {
        this.look = look
        this.group = AwardGroupLook.of(look.award.group)
        this.isEarned = isEarned
        this.share = share
        updateShader()
        invalidate()
    }

    private val radius get() = min(width / 2f, height / (1 + RIBBON_LENGTH))
    private val centerX get() = width / 2f

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        medal.rewind()
        repeat(MEDAL_POINTS) { index ->
            val angle = 2 * PI * index / MEDAL_POINTS
            val length = radius * MEDAL_SIZE * (1 + WAVE_HEIGHT * cos(angle * WAVES).toFloat())
            val x = centerX + length * sin(angle).toFloat()
            val y = radius - length * cos(angle).toFloat()
            if (index == 0) medal.moveTo(x, y) else medal.lineTo(x, y)
        }
        medal.close()
        val half = radius * 0.24f
        val end = radius * (1 + RIBBON_LENGTH)
        ribbon.rewind()
        ribbon.moveTo(centerX - half, radius)
        ribbon.lineTo(centerX + half, radius)
        ribbon.lineTo(centerX + half, end)
        ribbon.lineTo(centerX, end - half * 0.8f)
        ribbon.lineTo(centerX - half, end)
        ribbon.close()
        updateShader()
    }

    private fun updateShader() {
        if (width == 0) return
        paint.shader = null
        shader = LinearGradient(0f, 0f, width.toFloat(), 2 * radius, group.light, group.dark, Shader.TileMode.CLAMP)
    }

    private var shader: Shader? = null

    override fun onDraw(canvas: Canvas) {
        paint.style = Paint.Style.FILL
        // The ribbons come from under the medal
        paint.color = if (isEarned) group.dark else closedColor
        canvas.withRotation(RIBBON_ANGLE, centerX, radius) { drawPath(ribbon, paint) }
        canvas.withRotation(-RIBBON_ANGLE, centerX, radius) { drawPath(ribbon, paint) }

        if (isEarned) canvas.drawEarned() else canvas.drawClosed()
    }

    private fun Canvas.drawEarned() {
        paint.shader = shader
        drawPath(medal, paint)
        paint.shader = null
        paint.color = LIGHT_CIRCLE
        drawCircle(centerX, radius, radius * 0.64f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = radius * 0.06f
        paint.color = SHINE
        ring.setCircle(radius * 0.76f)
        drawArc(ring, SHINE_START, SHINE_LENGTH, false, paint)
        drawIcon()
    }

    private fun Canvas.drawClosed() {
        paint.color = closedColor
        drawPath(medal, paint)
        saveLayer(0f, 0f, width.toFloat(), height.toFloat(), greyPaint)
        drawIcon()
        restore()
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = radius * 0.09f
        ring.setCircle(radius * 0.7f)
        paint.color = trackColor
        drawOval(ring, paint)
        if (share <= 0f) return
        paint.color = group.dark
        drawArc(ring, TOP, FULL_CIRCLE * share, false, paint)
    }

    private fun RectF.setCircle(size: Float) = set(centerX - size, radius - size, centerX + size, radius + size)

    private fun Canvas.drawIcon() {
        iconPaint.textSize = radius * if (isEarned) 0.72f else 0.6f
        drawText(look.icon, centerX, radius - (iconPaint.ascent() + iconPaint.descent()) / 2, iconPaint)
    }

    private companion object {
        const val MEDAL_POINTS = 180
        const val MEDAL_SIZE = 0.94f
        const val WAVES = 12
        const val WAVE_HEIGHT = 0.05f
        const val RIBBON_LENGTH = 1.22f
        const val RIBBON_ANGLE = 22f
        const val LIGHT_CIRCLE = 0x99FFFFFF.toInt()
        const val SHINE = 0xCCFFFFFF.toInt()
        const val SHINE_START = 185f
        const val SHINE_LENGTH = 60f
        const val GREY_ALPHA = 110
        const val TOP = -90f
        const val FULL_CIRCLE = 360f
    }
}
