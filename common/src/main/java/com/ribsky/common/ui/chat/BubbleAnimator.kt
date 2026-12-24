package com.ribsky.common.ui.chat

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.RecyclerView
import java.util.WeakHashMap

// New messages rise into place, the old ones stay still when the user scrolls back to them
class BubbleAnimator(
    private val isTypingBubble: (RecyclerView.ViewHolder) -> Boolean,
) : DefaultItemAnimator() {

    private var lastPosition = RecyclerView.NO_POSITION
    private var isTyping = false
    private val animators = WeakHashMap<View, ObjectAnimator>()

    // The default fade waits until the message above is redrawn, the bubble would come too late
    override fun animateAdd(holder: RecyclerView.ViewHolder): Boolean {
        dispatchAddFinished(holder)
        return false
    }

    // The typing bubble leaves its place to the message at once
    override fun animateRemove(holder: RecyclerView.ViewHolder): Boolean {
        dispatchRemoveFinished(holder)
        return false
    }

    fun onAttached(holder: RecyclerView.ViewHolder) {
        val position = holder.bindingAdapterPosition
        if (position < lastPosition || (position == lastPosition && !isTyping)) return
        // The message takes the place of the typing bubble that has already risen
        val offset = if (position == lastPosition) 0f else 32 * holder.itemView.resources.displayMetrics.density
        lastPosition = position
        isTyping = isTypingBubble(holder)
        val view = holder.itemView
        animators[view] = ObjectAnimator.ofPropertyValuesHolder(
            view,
            PropertyValuesHolder.ofFloat(View.ALPHA, 0f, 1f),
            PropertyValuesHolder.ofFloat(View.TRANSLATION_Y, offset, 0f)
        ).apply {
            duration = 280
            interpolator = DecelerateInterpolator()
            start()
        }
    }

    // The view goes back to the pool and must not stop halfway
    fun onDetached(holder: RecyclerView.ViewHolder) {
        animators.remove(holder.itemView)?.end()
    }
}
