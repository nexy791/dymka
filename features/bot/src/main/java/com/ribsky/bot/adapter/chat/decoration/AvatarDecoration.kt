package com.ribsky.bot.adapter.chat.decoration

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory
import androidx.core.graphics.drawable.toBitmap
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.utils.ext.ResourceExt.Companion.drawable

/**
 * One avatar for all the messages of the cat in a row. It goes down to the newest one
 * and stays on the screen while a long answer is read.
 */
class AvatarDecoration(context: Context) : RecyclerView.ItemDecoration() {

    /** A message of the cat. */
    interface Message {
        /** Empty, it only keeps the bubbles away from the avatar. */
        val avatarPlace: View

        /** Where the avatar stands on, inside of the item. */
        val avatarBottom: Int
    }

    private val avatar = RoundedBitmapDrawableFactory
        .create(context.resources, context.drawable(commonDrawable.cat)!!.toBitmap())
        .apply { isCircular = true }

    private val rise = 32 * context.resources.displayMetrics.density

    private var lastPosition = RecyclerView.NO_POSITION
    private var lastView: View? = null
    private var lastBottom: Float? = null

    /** From 1 to 0, together with the bubble that rises into its place. */
    private val animator = ValueAnimator.ofFloat(1f, 0f).apply {
        duration = 280
        interpolator = DecelerateInterpolator()
    }
    private var distance = 0f
    private var isAppearing = false

    override fun onDraw(canvas: Canvas, parent: RecyclerView, state: RecyclerView.State) {
        var first: View? = null
        for (index in 0 until parent.childCount) {
            val child = parent.getChildAt(index)
            val message = parent.getMessage(child)
            if (message == null) {
                first = null
                continue
            }
            val start = first ?: child.also { first = it }
            val next = parent.getChildAt(index + 1)
            if (next != null && parent.getMessage(next) != null) continue

            val size = message.avatarPlace.height
            val screenEnd = parent.height - parent.paddingBottom
            val bottom = (child.top + message.avatarBottom)
                .coerceAtMost(screenEnd)
                // It does not go above the first message
                .coerceAtLeast(start.top + start.paddingTop + size)
                .toFloat()
            avatar.setBounds(0, 0, size, size)
            canvas.drawAvatar(
                left = child.left + message.avatarPlace.left.toFloat(),
                bottom = if (next == null) moveTo(bottom, parent, start, child) else bottom,
                alpha = if (next == null && isAppearing) 1 - progress else 1f
            )
        }
        // The newest message is not of the cat
        if (first == null) lastBottom = null
    }

    private val progress get() = if (animator.isRunning) animator.animatedValue as Float else 0f

    private fun moveTo(bottom: Float, parent: RecyclerView, first: View, last: View): Float {
        val position = parent.getChildLayoutPosition(last)
        // An answer takes the place of the typing bubble, but it is much longer
        val isReplaced = position == lastPosition && last !== lastView
        if (position > lastPosition || isReplaced) {
            isAppearing = parent.getChildLayoutPosition(first) > lastPosition
            distance = if (isAppearing) rise else (lastBottom ?: bottom) - bottom
            lastPosition = position
            lastView = last
            animator.removeAllUpdateListeners()
            animator.addUpdateListener { parent.invalidate() }
            animator.start()
        }
        return (bottom + distance * progress).also { lastBottom = it }
    }

    private fun Canvas.drawAvatar(left: Float, bottom: Float, alpha: Float) {
        avatar.alpha = (alpha * 255).toInt()
        val checkpoint = save()
        translate(left, bottom - avatar.bounds.height())
        avatar.draw(this)
        restoreToCount(checkpoint)
    }

    private fun RecyclerView.getMessage(child: View) = getChildViewHolder(child) as? Message
}
