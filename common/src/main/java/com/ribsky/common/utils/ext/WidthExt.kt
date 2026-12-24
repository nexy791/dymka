package com.ribsky.common.utils.ext

import android.view.ViewGroup
import androidx.core.view.updatePadding
import com.ribsky.common.R

class WidthExt {

    companion object {

        /**
         * On a wide screen the content of a list or of a scroll stays in the middle.
         * The view itself keeps the whole width, so a swipe works at the sides too.
         */
        fun ViewGroup.limitContentWidth() {
            val start = paddingLeft
            val end = paddingRight
            val maxWidth = resources.getDimensionPixelSize(R.dimen.content_max_width)
            clipToPadding = false
            fun update(width: Int) {
                val side = ((width - maxWidth) / 2).coerceAtLeast(0)
                if (paddingLeft == start + side && paddingRight == end + side) return
                updatePadding(left = start + side, right = end + side)
            }
            // The width of the window is right for almost every screen, so the first picture does not jump
            update(resources.displayMetrics.widthPixels)
            // The window has been turned or resized. A new padding is ignored until the layout is over
            addOnLayoutChangeListener { view, left, _, right, _, oldLeft, _, oldRight, _ ->
                if (right - left != oldRight - oldLeft) view.post { update(view.width) }
            }
        }
    }
}
