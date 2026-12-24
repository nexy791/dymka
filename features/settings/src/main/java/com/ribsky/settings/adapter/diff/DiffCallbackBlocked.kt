package com.ribsky.settings.adapter.diff

import androidx.recyclerview.widget.DiffUtil
import com.ribsky.domain.model.moderation.BlockedUserModel

object DiffCallbackBlocked : DiffUtil.ItemCallback<BlockedUserModel>() {
    override fun areItemsTheSame(oldItem: BlockedUserModel, newItem: BlockedUserModel): Boolean =
        oldItem.uid == newItem.uid

    override fun areContentsTheSame(oldItem: BlockedUserModel, newItem: BlockedUserModel): Boolean =
        oldItem == newItem
}
