package com.ribsky.lesson.adapter.chat.holder

import com.ribsky.common.databinding.ItemChatTypingBinding
import com.ribsky.lesson.adapter.chat.ChatAdapter
import com.ribsky.lesson.adapter.chat.holder.base.BaseViewHolder
import com.ribsky.lesson.model.ChatModel

class ChatTypingViewHolder(binding: ItemChatTypingBinding) :
    BaseViewHolder<ChatModel.Typing>(binding) {

    override fun bind(item: ChatModel.Typing, callback: ChatAdapter.OnChatClickListener) {}
}
