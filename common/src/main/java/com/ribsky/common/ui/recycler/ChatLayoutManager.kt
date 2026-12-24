package com.ribsky.common.ui.recycler

import android.content.Context
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * The usual list keeps its top in place when its height changes, so the keyboard covers the last message.
 * This one keeps the bottom.
 */
class ChatLayoutManager(context: Context) : LinearLayoutManager(context) {

    private var lastHeight = 0

    override fun onLayoutChildren(recycler: RecyclerView.Recycler, state: RecyclerView.State) {
        val change = height - lastHeight
        val lastChild = getChildAt(childCount - 1).takeIf { lastHeight > 0 && change != 0 }
        val position = lastChild?.let(::getPosition)
        val bottom = lastChild?.let { getDecoratedBottom(it) + change }
        super.onLayoutChildren(recycler, state)
        if (state.isPreLayout) return
        lastHeight = height
        if (position == null || bottom == null) return
        // A lower list has no place for the last message until it is scrolled
        val shift = findViewByPosition(position)?.let { getDecoratedBottom(it) - bottom } ?: -change
        if (shift != 0) scrollVerticallyBy(shift, recycler, state)
    }
}
