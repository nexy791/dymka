package com.ribsky.test.utils

import android.annotation.SuppressLint
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs

/**
 * The view follows the finger to the left and to the right. When it is dragged far enough, the
 * swipe is reported and the view stays where it is, otherwise it comes back.
 *
 * @param onDrag gets the way done, from -1 (left) to 1 (right)
 */
class SwipeTouchListener(
    private val isEnabled: () -> Boolean,
    private val onDrag: (progress: Float) -> Unit,
    private val onSwipe: (isRight: Boolean) -> Unit,
) : View.OnTouchListener {

    private var startX = 0f
    private var isDragging = false

    // There is nothing to click on the card: the answers below it can be clicked instead
    @SuppressLint("ClickableViewAccessibility")
    override fun onTouch(view: View, event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (!isEnabled()) return false
                isDragging = true
                startX = event.rawX
                view.animate().cancel()
                // The card may still be appearing
                view.alpha = 1f
                view.scaleX = 1f
                view.scaleY = 1f
            }

            MotionEvent.ACTION_MOVE -> if (isDragging) {
                view.translationX = event.rawX - startX
                view.rotation = getProgress(view) * MAX_ROTATION
                onDrag(getProgress(view))
            }

            MotionEvent.ACTION_UP -> if (isDragging) {
                isDragging = false
                if (abs(getProgress(view)) == 1f) onSwipe(view.translationX > 0) else moveBack(view)
            }

            MotionEvent.ACTION_CANCEL -> if (isDragging) {
                isDragging = false
                moveBack(view)
            }
        }
        return true
    }

    private fun getProgress(view: View): Float =
        (view.translationX / (view.width * SWIPE_DISTANCE)).coerceIn(-1f, 1f)

    private fun moveBack(view: View) {
        onDrag(0f)
        view.animate().translationX(0f).rotation(0f).setStartDelay(0).setDuration(200).start()
    }

    private companion object {
        const val SWIPE_DISTANCE = 0.3f
        const val MAX_ROTATION = 8f
    }
}
