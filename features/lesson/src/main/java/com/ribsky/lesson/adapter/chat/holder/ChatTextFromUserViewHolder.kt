package com.ribsky.lesson.adapter.chat.holder

import androidx.core.text.parseAsHtml
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.withSpokenStress
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadImage
import com.ribsky.lesson.adapter.chat.ChatAdapter
import com.ribsky.lesson.adapter.chat.holder.base.BaseViewHolder
import com.ribsky.lesson.databinding.ItemChatTextSpendingBinding
import com.ribsky.lesson.model.ChatModel

class ChatTextFromUserViewHolder(private val binding: ItemChatTextSpendingBinding) :
    BaseViewHolder<ChatModel.TextFromUser>(binding) {

    override fun bind(
        item: ChatModel.TextFromUser,
        callback: ChatAdapter.OnChatClickListener,
    ): Unit = with(binding) {
        text.text = item.text.parseAsHtml()
        text.contentDescription = "Ти: ${text.text.withSpokenStress()}"
        shapeableImageView.loadImage(photoUrl)
    }
}
