package com.ribsky.game.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.text.parseAsHtml
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.common.alias.commonColor
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenState
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.updateSpokenStress
import com.ribsky.common.utils.ext.ResourceExt.Companion.color
import com.ribsky.game.databinding.ItemAnswerBinding

class AnswerViewHolder(private val binding: ItemAnswerBinding) :
    RecyclerView.ViewHolder(binding.root) {

    fun bind(item: AnswerAdapter.Item, onClickListener: AnswerAdapter.OnClickListener) =
        with(binding) {
            tvTitle.text = item.name.parseAsHtml()
            tvTitle.updateSpokenStress()
            root.setSpokenState(
                when (item.status) {
                    AnswerAdapter.Status.DEFAULT -> null
                    AnswerAdapter.Status.CORRECT -> "Правильна відповідь"
                    AnswerAdapter.Status.WRONG -> "Неправильна відповідь"
                }
            )
            root.setCardBackgroundColor(
                root.context.color(
                    when (item.status) {
                        AnswerAdapter.Status.DEFAULT -> commonColor.md_theme_light_surface
                        AnswerAdapter.Status.CORRECT -> commonColor.answer_correct
                        AnswerAdapter.Status.WRONG -> commonColor.answer_wrong
                    }
                )
            )
            root.setOnClickListener { onClickListener.onClick(item.id) }
            root.isClickable = item.isEnabled
        }

    companion object {
        fun create(parent: ViewGroup): AnswerViewHolder = AnswerViewHolder(
            ItemAnswerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }
}
