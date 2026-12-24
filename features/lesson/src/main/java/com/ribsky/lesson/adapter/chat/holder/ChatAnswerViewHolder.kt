package com.ribsky.lesson.adapter.chat.holder

import androidx.core.text.parseAsHtml
import androidx.core.view.isGone
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.lesson.adapter.chat.ChatAdapter
import com.ribsky.lesson.adapter.chat.holder.base.BaseViewHolder
import com.ribsky.lesson.databinding.ItemChatAnswerBinding
import com.ribsky.lesson.model.ChatModel

class ChatAnswerViewHolder(private val binding: ItemChatAnswerBinding) :
    BaseViewHolder<ChatModel.Answer>(binding) {
    override fun bind(
        item: ChatModel.Answer,
        callback: ChatAdapter.OnChatClickListener,
    ) = with(binding) {
        text.text = item.text.parseAsHtml()

        btnNext.onTap {
            callback.onHintClick()
        }
        btnNext.isGone = !item.hasHint
        btnSolution.onTap {
            callback.onSolutionClick()
        }
        btnSolution.isGone = !item.hasSolution
    }
}
