package com.ribsky.game.adapter

import androidx.core.text.parseAsHtml
import com.ribsky.common.alias.commonColor
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenState
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.updateSpokenStress
import com.ribsky.common.utils.ext.ResourceExt.Companion.color
import com.ribsky.game.databinding.ItemAnswerBinding

class AnswerAdapter(private val onClick: (answerId: Int) -> Unit) :
    BindingAdapter<AnswerAdapter.Item, ItemAnswerBinding>(
        ItemAnswerBinding::inflate,
        itemCallback({ it.id })
    ) {

    data class Item(
        val id: Int,
        val name: String,
        val status: Status,
        val isEnabled: Boolean,
    )

    enum class Status { DEFAULT, CORRECT, WRONG }

    override fun ItemAnswerBinding.bind(item: Item) {
        tvTitle.text = item.name.parseAsHtml()
        tvTitle.updateSpokenStress()
        root.setSpokenState(
            when (item.status) {
                Status.DEFAULT -> null
                Status.CORRECT -> "Правильна відповідь"
                Status.WRONG -> "Неправильна відповідь"
            }
        )
        root.setCardBackgroundColor(
            root.context.color(
                when (item.status) {
                    Status.DEFAULT -> commonColor.md_theme_light_surface
                    Status.CORRECT -> commonColor.answer_correct
                    Status.WRONG -> commonColor.answer_wrong
                }
            )
        )
        root.setOnClickListener { onClick(item.id) }
        root.isClickable = item.isEnabled
    }
}
