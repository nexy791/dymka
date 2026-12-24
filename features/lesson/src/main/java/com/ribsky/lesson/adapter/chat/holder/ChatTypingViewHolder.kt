package com.ribsky.lesson.adapter.chat.holder

import android.view.LayoutInflater
import android.view.ViewGroup
import com.ribsky.common.databinding.ItemChatTypingBinding
import com.ribsky.lesson.adapter.chat.ChatAdapter
import com.ribsky.lesson.adapter.chat.holder.base.BaseViewHolder
import com.ribsky.lesson.model.ChatModel

class ChatTypingViewHolder(binding: ItemChatTypingBinding) :
    BaseViewHolder<ChatModel.Typing>(binding) {

    override fun bind(item: ChatModel.Typing, callback: ChatAdapter.OnChatClickListener) {}

    companion object {
        fun create(parent: ViewGroup): ChatTypingViewHolder {
            val binding = ItemChatTypingBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return ChatTypingViewHolder(binding)
        }
    }
}
