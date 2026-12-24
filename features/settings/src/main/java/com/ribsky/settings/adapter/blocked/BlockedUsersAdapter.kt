package com.ribsky.settings.adapter.blocked

import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.domain.model.moderation.BlockedUserModel
import com.ribsky.settings.databinding.ItemBlockedUserBinding

class BlockedUsersAdapter(private val onUnblock: (BlockedUserModel) -> Unit) :
    BindingAdapter<BlockedUserModel, ItemBlockedUserBinding>(
        ItemBlockedUserBinding::inflate,
        itemCallback({ it.uid })
    ) {

    override fun ItemBlockedUserBinding.bind(item: BlockedUserModel) {
        tvName.text = item.name
        btnUnblock.contentDescription = "Розблокувати: ${item.name}"
        btnUnblock.onTap { onUnblock(item) }
    }
}
