package com.ribsky.bot.adapter.chat.holder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.text.parseAsHtml
import androidx.core.view.isGone
import androidx.core.view.updatePadding
import com.ribsky.bot.adapter.chat.ChatAdapter
import com.ribsky.bot.adapter.chat.decoration.AvatarDecoration
import com.ribsky.bot.adapter.chat.holder.base.BaseViewHolder
import com.ribsky.bot.databinding.ItemChatTextBotBinding
import com.ribsky.bot.model.ChatModel
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenAction
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.updateSpokenStress
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.core.utils.SizeUtils.Companion.px

class ChatTextViewHolder(private val binding: ItemChatTextBotBinding) :
    BaseViewHolder<ChatModel>(binding), AvatarDecoration.Message {

    override val avatarPlace get() = binding.avatarPlace

    // A bubble with one line is lower than the avatar
    override val avatarBottom get() = maxOf(binding.container.bottom, binding.avatarPlace.bottom)

    override fun bind(
        item: ChatModel,
        callback: ChatAdapter.OnChatClickListener,
    ) = with(binding) {
        val item = item as ChatModel.Bot
        text.text = item.message.parseAsHtml()
        text.updateSpokenStress()
        root.updatePadding(top = if (isGroupStart) 8.px else 0)
        root.setSpokenAction("відкрити дії")
        tvLabel.apply {
            isGone = item.label == null
            text = item.label
        }
        root.onTap {
            callback.onTextClick(item.message, item.id)
        }
    }

    companion object {
        fun create(parent: ViewGroup): BaseViewHolder<ChatModel> {
            val binding = ItemChatTextBotBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return ChatTextViewHolder(binding)
        }
    }
}
