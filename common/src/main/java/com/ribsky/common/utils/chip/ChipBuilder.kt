package com.ribsky.common.utils.chip

import android.animation.AnimatorInflater
import android.content.Context
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import com.google.android.material.chip.Chip
import com.ribsky.common.R
import com.ribsky.common.alias.commonFont
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.core.utils.SizeUtils.Companion.px

class ChipBuilder {

    companion object {

        private fun Context.createChip(
            text: String,
            id: Int,
            isChecked: Boolean,
            checkable: Boolean = true,
            size: Float = 14f,
            callback: (Boolean) -> Unit,
        ): Chip {
            return Chip(this).apply {
                setText(text)
                setId(id)
                typeface = ResourcesCompat.getFont(this@createChip, commonFont.e_ukraine_regular)
                textSize = size
                isCheckable = checkable
                setChecked(isChecked)
                shapeAppearanceModel = shapeAppearanceModel.toBuilder()
                    .setAllCornerSizes(16.px.toFloat())
                    .build()
                val animator = ChipAnimator(this)
                setOnCheckedChangeListener { _, isChecked ->
                    animator.animate(isChecked)
                    callback(isChecked)
                }
                if (checkable) {
                    onTap(commonRaw.sound_pick) {}
                    stateListAnimator =
                        AnimatorInflater.loadStateListAnimator(context, R.animator.press_scale)
                }
            }
        }

        fun Fragment.createChip(
            text: String,
            id: Int,
            isChecked: Boolean,
            checkable: Boolean = true,
            size: Float = 14f,
            callback: (Boolean) -> Unit = {},
        ): Chip = requireContext().createChip(text, id, isChecked, checkable, size, callback)

    }

}