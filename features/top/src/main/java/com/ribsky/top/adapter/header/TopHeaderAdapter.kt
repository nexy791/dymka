package com.ribsky.top.adapter.header

import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatUserName
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadAvatar
import com.ribsky.top.adapter.top.topCallback
import com.ribsky.top.databinding.ItemProfileBinding
import com.ribsky.top.model.TopModel
import com.ribsky.top.utils.getSpokenScore

class TopHeaderAdapter(
    private val time: String,
    private val onClick: () -> Unit,
) : BindingAdapter<TopModel, ItemProfileBinding>(ItemProfileBinding::inflate, topCallback) {

    override fun ItemProfileBinding.bind(item: TopModel) {
        root.onTap { onClick() }
        tvName.text = item.name.formatUserName(item.hasPrem)
        tvDescription.text = when {
            item.position != -1 -> "${item.position} місце"
            item.type == TopModel.ViewType.BLITZ && item.blitzRecord == 0 -> "Зіграй бліц, щоб потрапити в топ"
            else -> "50+ місце"
        }
        tvDate.text = "Останнє оновлення: $time"
        ivAccount.loadAvatar(item.image)
        btnPlace.apply {
            text = item.value.toString()
            setIconResource(item.type.icon)
            contentDescription = getSpokenScore(item.value, item.type.icon)
        }
    }
}
