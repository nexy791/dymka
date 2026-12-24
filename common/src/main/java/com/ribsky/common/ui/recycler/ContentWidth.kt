package com.ribsky.common.ui.recycler

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.common.R

/**
 * Keeps the rows of a list in the middle of a wide screen, not wider than `content_max_width`.
 * The list itself stays as wide as the screen, so it can be scrolled at the edges too.
 *
 * @param isLimited false for the rows that take the whole width
 */
fun RecyclerView.limitContentWidth(isLimited: (position: Int) -> Boolean = { true }) {
    addItemDecoration(ContentWidthDecoration(resources.getDimensionPixelSize(R.dimen.content_max_width), isLimited))
    addOnLayoutChangeListener { _, left, _, right, _, oldLeft, _, oldRight, _ ->
        // A rotation or an unfolded screen
        if (right - left != oldRight - oldLeft) post { invalidateItemDecorations() }
    }
}

private class ContentWidthDecoration(
    private val maxWidth: Int,
    private val isLimited: (position: Int) -> Boolean,
) : RecyclerView.ItemDecoration() {

    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
        if (!isLimited(parent.getChildAdapterPosition(view))) return outRect.setEmpty()
        val side = ((parent.width - parent.paddingLeft - parent.paddingRight - maxWidth) / 2).coerceAtLeast(0)
        outRect.set(side, 0, side, 0)
    }
}
