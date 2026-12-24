package com.ribsky.common.ui.motion

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.util.AttributeSet
import android.view.animation.AccelerateDecelerateInterpolator

/** Slowly moves up and down. */
class FloatingImageView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) :
    LivingImageView(context, attrs) {

    override fun createAnimator() =
        ObjectAnimator.ofFloat(this, TRANSLATION_Y, 0f, -8 * resources.displayMetrics.density).apply {
            duration = 1800
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
        }
}
