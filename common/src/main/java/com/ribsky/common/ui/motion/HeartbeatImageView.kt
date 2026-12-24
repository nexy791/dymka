package com.ribsky.common.ui.motion

import android.animation.Keyframe
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.content.Context
import android.util.AttributeSet
import android.util.Property
import android.view.View

/** Two beats and a rest. */
class HeartbeatImageView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) :
    LivingImageView(context, attrs) {

    override fun createAnimator() =
        ObjectAnimator.ofPropertyValuesHolder(this, beat(SCALE_X), beat(SCALE_Y)).apply {
            duration = 1600
            repeatCount = ValueAnimator.INFINITE
        }

    private fun beat(property: Property<View, Float>) = PropertyValuesHolder.ofKeyframe(
        property,
        Keyframe.ofFloat(0f, 1f),
        Keyframe.ofFloat(0.12f, 1.25f),
        Keyframe.ofFloat(0.25f, 1f),
        Keyframe.ofFloat(0.37f, 1.15f),
        Keyframe.ofFloat(0.55f, 1f),
        Keyframe.ofFloat(1f, 1f),
    )
}
