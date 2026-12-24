package com.ribsky.settings.adapter.settings.holder

import android.content.res.ColorStateList
import android.graphics.drawable.RippleDrawable
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.color.MaterialColors
import com.google.android.material.shape.MaterialShapeDrawable
import com.google.android.material.shape.ShapeAppearanceModel
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenState
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.settings.R
import com.ribsky.settings.adapter.settings.SettingsAdapter
import com.ribsky.settings.databinding.ItemSettingsBinding
import com.ribsky.settings.model.Settings

class SettingsViewHolder(private val binding: ItemSettingsBinding) :
    RecyclerView.ViewHolder(binding.root) {

    /** The place in the group, see [com.ribsky.settings.adapter.settings.SettingsGroupDecoration]. */
    var isFirst = false
        private set
    var isLast = false
        private set

    fun bind(
        item: Settings.SettingsModel,
        onClickListener: SettingsAdapter.OnClickListener,
    ) = with(binding) {
        root.onTap {
            onClickListener.onClick(item.type)
        }
        tvTitle.text = item.title
        // With a big font there is no room for the value next to the title
        val isValueBelow = item.value != null && root.resources.configuration.fontScale >= BIG_FONT
        val description = if (isValueBelow) item.value else item.description
        tvDescription.text = description
        tvDescription.isVisible = description != null
        tvIcon.setImageResource(item.drawable)
        tvValue.text = item.value
        tvValue.isVisible = item.value != null && !isValueBelow
        icNext.isVisible = item.isChecked == null && item.value == null
        switchState.isVisible = item.isChecked != null
        switchState.isChecked = item.isChecked == true
        root.setSpokenState(item.isChecked?.let { if (it) "Увімкнено" else "Вимкнено" })
    }

    // The highlight of a pressed row has the same corners as the card
    fun setPlace(isFirst: Boolean, isLast: Boolean) {
        if (binding.root.background != null && this.isFirst == isFirst && this.isLast == isLast) return
        this.isFirst = isFirst
        this.isLast = isLast
        val radius = binding.root.resources.getDimension(R.dimen.settings_group_radius)
        val top = if (isFirst) radius else 0f
        val bottom = if (isLast) radius else 0f
        val shape = ShapeAppearanceModel.builder()
            .setTopLeftCornerSize(top)
            .setTopRightCornerSize(top)
            .setBottomLeftCornerSize(bottom)
            .setBottomRightCornerSize(bottom)
            .build()
        val color = MaterialColors.getColor(binding.root, androidx.appcompat.R.attr.colorControlHighlight)
        binding.root.background =
            RippleDrawable(ColorStateList.valueOf(color), null, MaterialShapeDrawable(shape))
    }

    private companion object {
        const val BIG_FONT = 1.3f
    }
}
