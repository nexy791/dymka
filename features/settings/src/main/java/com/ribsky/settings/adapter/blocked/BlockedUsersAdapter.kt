package com.ribsky.settings.adapter.blocked

import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import com.ribsky.domain.model.moderation.BlockedUserModel
import com.ribsky.settings.adapter.blocked.holder.BlockedUserViewHolder
import com.ribsky.settings.adapter.diff.DiffCallbackBlocked

class BlockedUsersAdapter(private val onUnblock: (BlockedUserModel) -> Unit) :
    ListAdapter<BlockedUserModel, BlockedUserViewHolder>(DiffCallbackBlocked) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BlockedUserViewHolder =
        BlockedUserViewHolder.create(parent)

    override fun onBindViewHolder(holder: BlockedUserViewHolder, position: Int) {
        holder.bind(getItem(position), onUnblock)
    }
}
