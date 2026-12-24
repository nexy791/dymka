package com.ribsky.top.adapter.header

import androidx.core.view.isVisible
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatUserName
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadAvatar
import com.ribsky.domain.model.top.TOP_PLACES
import com.ribsky.top.adapter.top.topCallback
import com.ribsky.top.databinding.ItemProfileBinding
import com.ribsky.top.model.TopModel
import com.ribsky.top.utils.getMedal
import com.ribsky.top.utils.getSpokenScore

class TopHeaderAdapter(
    private val time: String,
    private val onClick: () -> Unit,
) : BindingAdapter<TopModel, ItemProfileBinding>(ItemProfileBinding::inflate, topCallback) {

    override fun ItemProfileBinding.bind(item: TopModel) {
        root.onTap { onClick() }
        tvName.text = item.name.formatUserName(item.hasPrem)
        tvDescription.text = when {
            item.position != -1 -> listOfNotNull(getMedal(item.position), "${item.position} місце").joinToString(" ")
            item.type == TopModel.ViewType.BLITZ && item.blitzRecord == 0 -> "Зіграй бліц, щоб потрапити в топ"
            else -> "$TOP_PLACES+ місце"
        }
        // Without a record the line above already tells what to do
        val goal = when {
            item.position == 1 -> "Ти на першому місці 😻"
            item.type == TopModel.ViewType.BLITZ && item.value == 0 -> null
            else -> item.goal?.getText(item.type)
        }
        tvGoal.text = goal
        tvGoal.isVisible = goal != null
        tvDate.text = "Останнє оновлення: $time"
        ivAccount.loadAvatar(item.image)
        btnPlace.apply {
            text = item.value.toString()
            setIconResource(item.type.icon)
            contentDescription = getSpokenScore(item.value, item.type.icon)
        }
    }
}
