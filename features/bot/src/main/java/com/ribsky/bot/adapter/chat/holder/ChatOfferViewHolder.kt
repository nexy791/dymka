package com.ribsky.bot.adapter.chat.holder

import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import com.ribsky.bot.adapter.chat.ChatAdapter
import com.ribsky.bot.adapter.chat.decoration.AvatarDecoration
import com.ribsky.bot.adapter.chat.holder.base.BaseViewHolder
import com.ribsky.bot.databinding.ItemChatOfferBinding
import com.ribsky.bot.databinding.ItemChatQuestionBinding
import com.ribsky.bot.model.ChatModel
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.ui.recycler.inflateItem
import com.ribsky.core.utils.SizeUtils.Companion.px

class ChatOfferViewHolder(
    private val binding: ItemChatOfferBinding,
    private val onQuestionClick: (ChatModel.Question) -> Unit,
) : BaseViewHolder<ChatModel>(binding), AvatarDecoration.Message {

    override val avatarPlace get() = binding.avatarPlace

    override val avatarBottom get() = maxOf(binding.text.bottom, binding.avatarPlace.bottom)

    override fun bind(
        item: ChatModel,
        callback: ChatAdapter.OnChatClickListener,
    ) = with(binding) {
        val item = item as ChatModel.Offer
        text.text = item.message
        root.updatePadding(top = if (isGroupStart) 8.px else 0)
        chipGroup.isVisible = item.questions.isNotEmpty()
        chipGroup.removeAllViews()
        item.questions.forEach { question ->
            val button = chipGroup.inflateItem(ItemChatQuestionBinding::inflate).root
            button.text = question.label
            button.onTap(commonRaw.sound_pick) { onQuestionClick(question) }
            chipGroup.addView(button)
        }
    }
}
