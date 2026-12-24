package com.ribsky.common.ui.chat

import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

/** The messages of a chat, a new one rises into its place. */
abstract class BubbleAdapter<T : Any, VH : RecyclerView.ViewHolder>(
    callback: DiffUtil.ItemCallback<T>,
    isTypingBubble: (RecyclerView.ViewHolder) -> Boolean,
) : ListAdapter<T, VH>(callback) {

    private val bubbleAnimator = BubbleAnimator(isTypingBubble)

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        recyclerView.itemAnimator = bubbleAnimator
    }

    override fun onViewAttachedToWindow(holder: VH) = bubbleAnimator.onAttached(holder)

    override fun onViewDetachedFromWindow(holder: VH) = bubbleAnimator.onDetached(holder)
}
