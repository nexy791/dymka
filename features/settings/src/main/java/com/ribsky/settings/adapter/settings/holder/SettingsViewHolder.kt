package com.ribsky.settings.adapter.settings.holder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenState
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.settings.adapter.settings.SettingsAdapter
import com.ribsky.settings.databinding.ItemSettingsBinding
import com.ribsky.settings.model.Settings

class SettingsViewHolder(private val binding: ItemSettingsBinding) :
    RecyclerView.ViewHolder(binding.root) {
    fun bind(
        item: Settings.SettingsModel,
        onClickListener: SettingsAdapter.OnClickListener,
    ) = with(binding) {
        root.onTap {
            onClickListener.onClick(item.type)
        }
        tvTitle.text = item.title
        tvIcon.setImageResource(item.drawable)
        icNext.isVisible = item.isChecked == null
        switchState.isVisible = item.isChecked != null
        switchState.isChecked = item.isChecked == true
        root.setSpokenState(item.isChecked?.let { if (it) "Увімкнено" else "Вимкнено" })
    }

    companion object {
        fun create(parent: ViewGroup): SettingsViewHolder {
            val binding = ItemSettingsBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return SettingsViewHolder(binding)
        }
    }
}
