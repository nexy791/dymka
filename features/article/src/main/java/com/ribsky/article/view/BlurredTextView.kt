package com.ribsky.article.view

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.AttributeSet
import android.view.View
import androidx.core.content.res.ResourcesCompat
import com.ribsky.common.alias.commonFont
import kotlin.math.max
import kotlin.math.min

/**
 * Shows only the shape of a text. It is drawn very small, blurred and stretched,
 * so it looks alike on all versions of Android, and TalkBack has nothing to read.
 */
class BlurredTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    /** One pixel of the small picture. */
    private val scale = 3 * resources.displayMetrics.density

    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = resources.getDimension(com.ribsky.article.R.dimen.article_text)
        typeface = ResourcesCompat.getFont(context, commonFont.e_ukraine_regular)
    }
    private val picturePaint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val place = Rect()
    private var picture: Bitmap? = null

    private var text: CharSequence = ""

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    fun setText(text: CharSequence) {
        this.text = text
        updatePicture()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        updatePicture()
    }

    private fun updatePicture() {
        picture = if (width > 0 && height > 0 && text.isNotBlank()) createPicture() else null
        invalidate()
    }

    private fun createPicture(): Bitmap {
        val picture = Bitmap.createBitmap(
            max(1, (width / scale).toInt()),
            max(1, (height / scale).toInt()),
            Bitmap.Config.ARGB_8888
        )
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, textPaint, width - paddingStart - paddingEnd)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(0f, LINE_SPACING)
            .build()
        // The blur needs some place around the text
        val bottom = height - paddingBottom
        Canvas(picture).apply {
            scale(1 / scale, 1 / scale)
            clipRect(0, 0, this@BlurredTextView.width, bottom)
            translate(paddingStart.toFloat(), paddingTop.toFloat())
            layout.draw(this)
        }
        return picture.apply { blur() }
    }

    /** Three simple blurs together look like a soft one. The colour is always white, only the alpha changes. */
    private fun Bitmap.blur() {
        val pixels = IntArray(width * height)
        getPixels(pixels, 0, width, 0, 0, width, height)
        val alpha = IntArray(pixels.size) { Color.alpha(pixels[it]) }
        repeat(BLUR_TIMES) {
            alpha.blurLines(count = height, length = width, lineStep = width, step = 1)
            alpha.blurLines(count = width, length = height, lineStep = 1, step = width)
        }
        setPixels(IntArray(pixels.size) { Color.argb(alpha[it], 255, 255, 255) }, 0, width, 0, 0, width, height)
    }

    private fun IntArray.blurLines(count: Int, length: Int, lineStep: Int, step: Int) {
        val line = IntArray(length)
        repeat(count) { index ->
            val start = index * lineStep
            for (i in 0 until length) line[i] = this[start + i * step]
            for (i in 0 until length) {
                var sum = 0
                for (j in max(0, i - BLUR_RADIUS)..min(length - 1, i + BLUR_RADIUS)) sum += line[j]
                this[start + i * step] = sum / (2 * BLUR_RADIUS + 1)
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        val picture = picture ?: return
        place.set(0, 0, width, height)
        canvas.drawBitmap(picture, null, place, picturePaint)
    }

    private companion object {
        const val BLUR_RADIUS = 2
        const val BLUR_TIMES = 2
        const val LINE_SPACING = 1.3f
    }
}
