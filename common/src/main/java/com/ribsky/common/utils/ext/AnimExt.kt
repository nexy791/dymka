package com.ribsky.common.utils.ext

import android.animation.ValueAnimator
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateInterpolator
import android.view.animation.CycleInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.TextView
import androidx.core.animation.doOnEnd
import androidx.core.view.children
import androidx.core.view.doOnPreDraw
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import androidx.transition.TransitionManager
import com.google.android.material.transition.MaterialFadeThrough
import com.ribsky.common.R

// Short entrances and answers to a tap. The phone setting that removes animations turns them off
class AnimExt {

    companion object {

        private const val CASCADE_STEP = 45L
        private const val CASCADE_LIMIT = 8
        private const val CASCADE_TIME = 300L

        fun View.popIn(delay: Long = 0) {
            alpha = 0f
            scaleX = 0.8f
            scaleY = 0.8f
            animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setStartDelay(delay)
                .setDuration(400)
                .setInterpolator(OvershootInterpolator(1.4f))
                .start()
        }

        fun ViewGroup.cascadeIn(delay: Long = 0) = children.forEachIndexed { index, view ->
            view.alpha = 0f
            view.translationY = 24 * resources.displayMetrics.density
            view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(delay + index.coerceAtMost(CASCADE_LIMIT) * CASCADE_STEP)
                .setDuration(CASCADE_TIME)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }

        // The cards come one after another. A list that is already on the screen stays where it is
        fun RecyclerView.showInTurn() {
            // While a fade-out runs, the list counts as shown and disappears at its end
            TransitionManager.endTransitions(this)
            if (isShown) return
            isVisible = true
            // It would fade the same cards in at the same time
            val changes = itemAnimator ?: return
            itemAnimator = null
            doOnPreDraw {
                cascadeIn()
                // A row that moves earlier would stop the cascade halfway, and the cards would stay transparent
                postDelayed({ itemAnimator = changes }, CASCADE_LIMIT * CASCADE_STEP + CASCADE_TIME)
            }
        }

        // The screens of the bottom menu fade one into another
        fun Fragment.setTabMotion() {
            enterTransition = MaterialFadeThrough()
            exitTransition = MaterialFadeThrough()
            reenterTransition = MaterialFadeThrough()
            returnTransition = MaterialFadeThrough()
        }

        fun View.zoomIn() {
            resetMotion()
            alpha = 0f
            scaleX = 1.8f
            scaleY = 1.8f
            animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setStartDelay(0)
                .setDuration(350)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }

        // TalkBack reads the result at once
        fun TextView.countUp(
            to: Int,
            from: Int = 0,
            delay: Long = 0,
            format: (Int) -> String = Int::toString,
        ) {
            finishCount()
            val description = contentDescription
            text = format(from)
            contentDescription = description ?: format(to)
            val animator = ValueAnimator.ofInt(from, to).apply {
                startDelay = delay
                duration = 700
                interpolator = DecelerateInterpolator()
                addUpdateListener { text = format(it.animatedValue as Int) }
                doOnEnd { contentDescription = description }
            }
            setTag(R.id.count_animator, animator)
            animator.start()
        }

        fun TextView.finishCount() {
            val animator = getTag(R.id.count_animator) as? ValueAnimator
            if (animator?.isStarted == true) animator.end()
        }

        // The old number goes up, the new one takes its place from below
        fun TextView.flipTo(value: String) {
            resetMotion()
            if (text.toString() == value) return
            val shift = height / 2f
            animate()
                .translationY(-shift)
                .alpha(0f)
                .setStartDelay(0)
                .setDuration(120)
                .setInterpolator(AccelerateInterpolator())
                .withEndAction {
                    text = value
                    translationY = shift
                    animate()
                        .translationY(0f)
                        .alpha(1f)
                        .setDuration(300)
                        .setInterpolator(OvershootInterpolator(2f))
                        .start()
                }
                .start()
        }

        // Both come back to the place they started from
        fun View.pulse(scale: Float = 1.03f) {
            resetMotion()
            animate()
                .scaleX(scale)
                .scaleY(scale)
                .setStartDelay(0)
                .setDuration(300)
                .setInterpolator(CycleInterpolator(0.5f))
                .start()
        }

        fun View.shake() {
            resetMotion()
            animate()
                .translationX(6 * resources.displayMetrics.density)
                .setStartDelay(0)
                .setDuration(350)
                .setInterpolator(CycleInterpolator(3f))
                .start()
        }

        fun View.resetMotion() {
            animate().cancel()
            alpha = 1f
            translationX = 0f
            translationY = 0f
            scaleX = 1f
            scaleY = 1f
        }
    }
}
