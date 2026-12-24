package com.ribsky.settings.adapter.blocked.holder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.domain.model.moderation.BlockedUserModel
import com.ribsky.settings.databinding.ItemBlockedUserBinding

class BlockedUserViewHolder(private val binding: ItemBlockedUserBinding) :
    RecyclerView.ViewHolder(binding.root) {

    fun bind(user: BlockedUserModel, onUnblock: (BlockedUserModel) -> Unit) = with(binding) {
        tvName.text = user.name
        btnUnblock.contentDescription = "Розблокувати: ${user.name}"
        btnUnblock.onTap { onUnblock(user) }
    }

    companion object {
        fun create(parent: ViewGroup) = BlockedUserViewHolder(
            ItemBlockedUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }
}
