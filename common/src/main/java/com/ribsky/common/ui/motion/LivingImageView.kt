package com.ribsky.common.ui.motion

import android.animation.Animator
import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatImageView

/** A picture with an endless movement. It stops while nobody sees the picture. */
abstract class LivingImageView(context: Context, attrs: AttributeSet?) :
    AppCompatImageView(context, attrs) {

    private val animator by lazy { createAnimator() }

    protected abstract fun createAnimator(): Animator

    override fun onVisibilityAggregated(isVisible: Boolean) {
        super.onVisibilityAggregated(isVisible)
        if (!isVisible) animator.cancel() else if (!animator.isStarted) animator.start()
    }
}
