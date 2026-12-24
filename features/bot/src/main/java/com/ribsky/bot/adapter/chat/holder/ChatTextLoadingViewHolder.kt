package com.ribsky.bot.adapter.chat.holder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isInvisible
import com.ribsky.bot.adapter.chat.ChatAdapter
import com.ribsky.bot.adapter.chat.decoration.AvatarDecoration
import com.ribsky.bot.adapter.chat.holder.base.BaseViewHolder
import com.ribsky.bot.model.ChatModel
import com.ribsky.common.databinding.ItemChatTypingBinding

class ChatTextLoadingViewHolder(private val binding: ItemChatTypingBinding) :
    BaseViewHolder<ChatModel>(binding), AvatarDecoration.Message {

    init {
        // The lessons use the same bubble with an avatar of its own
        binding.shapeableImageView.isInvisible = true
    }

    override val avatarPlace get() = binding.shapeableImageView
    override val avatarBottom get() = binding.typingDots.bottom

    override fun bind(
        item: ChatModel,
        callback: ChatAdapter.OnChatClickListener,
    ) = with(binding) {
    }

    companion object {
        fun create(parent: ViewGroup): BaseViewHolder<ChatModel> {
            val binding = ItemChatTypingBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return ChatTextLoadingViewHolder(binding)
        }
    }
}
