package com.ribsky.settings.adapter.settings

import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.common.ui.recycler.inflateItem
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.settings.R
import com.ribsky.settings.adapter.settings.holder.LabelViewHolder
import com.ribsky.settings.adapter.settings.holder.SettingsViewHolder
import com.ribsky.settings.adapter.settings.holder.VersionViewHolder
import com.ribsky.settings.databinding.ItemLabelBinding
import com.ribsky.settings.databinding.ItemSettingsBinding
import com.ribsky.settings.databinding.ItemVersionBinding
import com.ribsky.settings.model.Settings

class SettingsAdapter(
    private val onVersionClick: () -> Unit,
    private val onClickListener: OnClickListener,
) :
    ListAdapter<Settings, RecyclerView.ViewHolder>(
        // The row stays the same, so the switch moves smoothly
        itemCallback({ it.id }, payload = { _, _ -> Unit })
    ) {

    fun interface OnClickListener {
        fun onClick(item: Settings.Type)
    }

    override fun getItemViewType(position: Int): Int = when (getItem(position)) {
        is Settings.LabelModel -> R.layout.item_label
        is Settings.SettingsModel -> R.layout.item_settings
        is Settings.VersionModel -> R.layout.item_version
        else -> error("error with viewType")
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            R.layout.item_label -> LabelViewHolder(parent.inflateItem(ItemLabelBinding::inflate))
            R.layout.item_settings -> SettingsViewHolder(parent.inflateItem(ItemSettingsBinding::inflate))
            R.layout.item_version -> VersionViewHolder(parent.inflateItem(ItemVersionBinding::inflate))
            else -> error("bad viewType")
        }
    }

    private fun isRow(position: Int): Boolean =
        currentList.getOrNull(position) is Settings.SettingsModel

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is Settings.LabelModel -> (holder as LabelViewHolder).bind(item)
            is Settings.SettingsModel -> (holder as SettingsViewHolder).run {
                bind(item, onClickListener)
                setPlace(isFirst = !isRow(position - 1), isLast = !isRow(position + 1))
            }

            is Settings.VersionModel -> (holder as VersionViewHolder).bind(item, onVersionClick)
        }
    }
}
