package com.ribsky.lesson.adapter.chat.factory.viewholder

import android.view.ViewGroup
import com.ribsky.common.R.layout as commonLayout
import com.ribsky.common.databinding.ItemChatTypingBinding
import com.ribsky.common.ui.recycler.inflateItem
import com.ribsky.lesson.R
import com.ribsky.lesson.adapter.chat.holder.*
import com.ribsky.lesson.adapter.chat.holder.ChatTypingViewHolder
import com.ribsky.lesson.adapter.chat.holder.base.BaseViewHolder
import com.ribsky.lesson.databinding.ItemChatAnswerBinding
import com.ribsky.lesson.databinding.ItemChatChipsBinding
import com.ribsky.lesson.databinding.ItemChatImageBinding
import com.ribsky.lesson.databinding.ItemChatMistakeBinding
import com.ribsky.lesson.databinding.ItemChatResumeBinding
import com.ribsky.lesson.databinding.ItemChatTestBinding
import com.ribsky.lesson.databinding.ItemChatTextBinding
import com.ribsky.lesson.databinding.ItemChatTextSpendingBinding
import com.ribsky.lesson.model.ChatModel

class ViewHolderFactoryImpl : ViewHolderFactory {
    @Suppress("UNCHECKED_CAST")
    override fun createViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder<ChatModel> {
        return when (viewType) {
            R.layout.item_chat_text -> ChatTextViewHolder(parent.inflateItem(ItemChatTextBinding::inflate))
            R.layout.item_chat_text_spending -> ChatTextFromUserViewHolder(parent.inflateItem(ItemChatTextSpendingBinding::inflate))
            R.layout.item_chat_chips -> ChatChipsViewHolder(parent.inflateItem(ItemChatChipsBinding::inflate))
            R.layout.item_chat_test -> ChatTestHolderView(parent.inflateItem(ItemChatTestBinding::inflate))
            R.layout.item_chat_mistake -> ChatMistakeViewHolder(parent.inflateItem(ItemChatMistakeBinding::inflate))
            R.layout.item_chat_image -> ChatImageHolderView(parent.inflateItem(ItemChatImageBinding::inflate))
            R.layout.item_chat_answer -> ChatAnswerViewHolder(parent.inflateItem(ItemChatAnswerBinding::inflate))
            R.layout.item_chat_resume -> ChatResumeViewHolder(parent.inflateItem(ItemChatResumeBinding::inflate))
            commonLayout.item_chat_typing -> ChatTypingViewHolder(parent.inflateItem(ItemChatTypingBinding::inflate))
            else -> throw IllegalArgumentException("Unknown view type")
        } as BaseViewHolder<ChatModel>
    }
}
