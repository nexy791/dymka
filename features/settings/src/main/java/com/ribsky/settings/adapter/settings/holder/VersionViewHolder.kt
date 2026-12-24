package com.ribsky.settings.adapter.settings.holder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.settings.databinding.ItemVersionBinding
import com.ribsky.settings.model.Settings

class VersionViewHolder(private val binding: ItemVersionBinding) :
    RecyclerView.ViewHolder(binding.root) {
    // Without the sound and the vibration of a button: it looks like a plain text
    fun bind(item: Settings.VersionModel, onClick: () -> Unit) = with(binding) {
        tvVersion.text = "Версія ${item.version}"
        tvVersion.isSoundEffectsEnabled = false
        tvVersion.setOnClickListener { onClick() }
    }

    companion object {
        fun create(parent: ViewGroup): VersionViewHolder {
            val binding = ItemVersionBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return VersionViewHolder(binding)
        }
    }
}
