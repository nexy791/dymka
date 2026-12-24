package com.ribsky.settings.adapter.collaboration

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.common.databinding.ItemCollaborationBinding
import com.ribsky.common.ui.collaboration.onOpen
import com.ribsky.common.ui.recycler.BindingHolder
import com.ribsky.common.ui.recycler.inflateItem

/** The banner above the settings that opens the screen about working together. */
class CollaborationAdapter(private val onClick: () -> Unit) :
    RecyclerView.Adapter<BindingHolder<ItemCollaborationBinding>>() {

    override fun getItemCount(): Int = 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BindingHolder<ItemCollaborationBinding> =
        BindingHolder(parent.inflateItem(ItemCollaborationBinding::inflate))

    override fun onBindViewHolder(holder: BindingHolder<ItemCollaborationBinding>, position: Int) =
        holder.binding.onOpen(onClick)
}
