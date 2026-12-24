package com.ribsky.lesson.adapter.chat.holder

import androidx.core.view.isGone
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.lesson.adapter.chat.ChatAdapter
import com.ribsky.lesson.adapter.chat.holder.base.BaseViewHolder
import com.ribsky.lesson.databinding.ItemChatResumeBinding
import com.ribsky.lesson.model.ChatModel

class ChatResumeViewHolder(private val binding: ItemChatResumeBinding) :
    BaseViewHolder<ChatModel.Resume>(binding) {

    override fun bind(item: ChatModel.Resume, callback: ChatAdapter.OnChatClickListener) = with(binding) {
        btnRestart.isGone = !item.canRestart
        btnRestart.onTap { callback.onRestartClick() }
    }
}
