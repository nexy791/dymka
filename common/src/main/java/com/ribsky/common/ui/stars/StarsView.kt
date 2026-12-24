package com.ribsky.common.ui.stars

import android.animation.Animator
import android.animation.Keyframe
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.content.Context
import android.util.AttributeSet
import android.util.Property
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.core.content.withStyledAttributes
import androidx.core.view.children
import com.ribsky.common.R

/** Three stars of a lesson. Every new star turns its face and gets full, one after another. */
class StarsView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) :
    LinearLayout(context, attrs) {

    private enum class Motion { GROW, JUMP, CHEER }

    private var motion = Motion.GROW
    private val animators = mutableListOf<Animator>()

    /** Full stars, 0..3. */
    var stars = 0
        set(value) {
            val new = value.coerceIn(0, COUNT)
            if (new == field) return
            val old = field
            field = new
            describe()
            finishMotion()
            for (index in old until new) animators += fill(index, delay = (index - old) * STEP)
            animators.forEach(Animator::start)
        }

    init {
        gravity = Gravity.CENTER
        // A star is bigger than its place while it moves
        clipChildren = false
        clipToPadding = false
        context.withStyledAttributes(attrs, R.styleable.StarsView) {
            motion = Motion.entries[getInt(R.styleable.StarsView_starMotion, 0)]
            val size = getDimensionPixelSize(R.styleable.StarsView_starSize, 0)
            val color = getColor(R.styleable.StarsView_starColor, context.getColor(R.color.blue))
            repeat(COUNT) {
                val star = ImageView(context).apply {
                    setColorFilter(color)
                    // The row is read as a whole
                    importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
                }
                addView(star, LayoutParams(size, size))
            }
        }
        describe()
        finishMotion()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        finishMotion()
    }

    private fun describe() {
        contentDescription = "Зірок: $stars з $COUNT"
    }

    /** Every star stands still. Stars that wait for their turn stay empty until it comes. */
    private fun finishMotion() {
        animators.forEach(Animator::cancel)
        animators.clear()
        children.forEachIndexed { index, star ->
            star.show(isFull = index < stars)
            star.rotation = 0f
            star.rotationY = 0f
            star.translationY = 0f
            star.scaleX = 1f
            star.scaleY = 1f
        }
    }

    private fun View.show(isFull: Boolean) = (this as ImageView).setImageResource(
        if (isFull) R.drawable.ic_round_rating_star_24 else R.drawable.ic_round_rating_star_border_24
    )

    private fun fill(index: Int, delay: Long): Animator {
        val star = getChildAt(index)
        star.show(isFull = false)
        return ObjectAnimator.ofPropertyValuesHolder(star, *curves()).apply {
            duration = DURATION
            startDelay = delay
            var isFull = false
            addUpdateListener {
                if (!isFull && it.animatedFraction >= FULL_FROM) {
                    isFull = true
                    star.show(isFull = true)
                }
            }
        }
    }

    private fun curves(): Array<PropertyValuesHolder> {
        val jump = JUMP * resources.displayMetrics.density
        // The star is seen from its edge exactly when the picture changes
        val turn = curve(ROTATION_Y, 0f to 0f, FULL_FROM to 90f, FULL_FROM to -90f, 0.5f to 0f, 1f to 0f)
        val grow = arrayOf(0f to 1f, 0.3f to 0.75f, 0.65f to 1.5f, 1f to 1f)
        return when (motion) {
            Motion.GROW -> arrayOf(turn, curve(SCALE_X, *grow), curve(SCALE_Y, *grow))
            Motion.JUMP -> arrayOf(turn, curve(TRANSLATION_Y, 0f to 0f, 0.4f to -jump, 0.65f to -jump, 1f to 0f))
            Motion.CHEER -> arrayOf(
                curve(SCALE_X, *grow),
                curve(SCALE_Y, *grow),
                curve(TRANSLATION_Y, 0f to 0f, 0.3f to jump, 0.65f to -jump, 1f to 0f),
                curve(ROTATION, 0f to 0f, 0.1f to 14f, 0.2f to -14f, 0.3f to 14f, 0.4f to -14f, 0.5f to 0f, 1f to 0f),
            )
        }
    }

    private fun curve(property: Property<View, Float>, vararg points: Pair<Float, Float>) =
        PropertyValuesHolder.ofKeyframe(
            property,
            *points.map { (time, value) -> Keyframe.ofFloat(time, value) }.toTypedArray()
        )

    private companion object {
        const val COUNT = 3
        const val STEP = 200L
        const val DURATION = 1000L
        const val FULL_FROM = 0.25f
        const val JUMP = 10
    }
}
