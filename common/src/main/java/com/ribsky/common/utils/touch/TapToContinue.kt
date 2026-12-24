package com.ribsky.common.utils.touch

import android.content.Context
import android.os.SystemClock
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View

/**
 * While a result is shown, a tap on any place of the screen goes on. The [buttons] keep their own
 * taps. The activity passes its touches to [onTouch].
 */
class TapToContinue(
    context: Context,
    private val buttons: List<View>,
    private val action: () -> Unit,
) {

    private var shownAt: Long? = null

    private val detector = GestureDetector(
        context,
        object : GestureDetector.SimpleOnGestureListener() {

            override fun onSingleTapUp(event: MotionEvent): Boolean {
                val shownAt = shownAt ?: return false
                // A finger that was late with its answer must not hide the result
                if (event.downTime - shownAt < MIN_TIME || buttons.any { it.isUnder(event) }) return false
                action()
                return true
            }
        }
    )

    fun setWaiting(isWaiting: Boolean) {
        shownAt = if (isWaiting) shownAt ?: SystemClock.uptimeMillis() else null
    }

    fun onTouch(event: MotionEvent) {
        detector.onTouchEvent(event)
    }

    private fun View.isUnder(event: MotionEvent): Boolean {
        if (!isShown) return false
        val (left, top) = IntArray(2).also { getLocationOnScreen(it) }
        return event.rawX >= left && event.rawX < left + width && event.rawY >= top && event.rawY < top + height
    }

    private companion object {
        const val MIN_TIME = 400L
    }
}
