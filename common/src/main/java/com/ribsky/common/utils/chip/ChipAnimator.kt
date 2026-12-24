package com.ribsky.common.utils.chip

import android.R.attr.state_checked
import android.R.attr.state_enabled
import android.animation.ValueAnimator
import android.content.res.ColorStateList
import androidx.core.animation.doOnEnd
import androidx.core.graphics.ColorUtils
import com.google.android.material.chip.Chip

// A chip switches its colors at once, this fades them from one state to the other
class ChipAnimator(private val chip: Chip) {

    private val background = chip.chipBackgroundColor!!
    private val stroke = chip.chipStrokeColor!!
    private val text = chip.textColors
    private var animator: ValueAnimator? = null

    fun animate(isChecked: Boolean) {
        animator?.cancel()
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 200
            addUpdateListener {
                val part = if (isChecked) it.animatedFraction else 1 - it.animatedFraction
                chip.chipBackgroundColor = background.between(part)
                chip.chipStrokeColor = stroke.between(part)
                chip.setTextColor(text.between(part))
            }
            // Also after a cancel: the next animation starts from the plain colors
            doOnEnd {
                chip.chipBackgroundColor = background
                chip.chipStrokeColor = stroke
                chip.setTextColor(text)
            }
            start()
        }
    }

    private fun ColorStateList.between(checkedPart: Float): ColorStateList {
        val normal = getColorForState(intArrayOf(state_enabled), defaultColor)
        val checked = getColorForState(intArrayOf(state_enabled, state_checked), defaultColor)
        return ColorStateList.valueOf(ColorUtils.blendARGB(normal, checked, checkedPart))
    }
}
