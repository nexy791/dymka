package com.ribsky.bot.adapter.chat

import android.view.ViewGroup
import com.ribsky.bot.R
import com.ribsky.bot.adapter.chat.holder.ChatTextFromUserViewHolder
import com.ribsky.bot.adapter.chat.holder.ChatTextLoadingViewHolder
import com.ribsky.bot.adapter.chat.holder.ChatTextViewHolder
import com.ribsky.bot.adapter.chat.holder.base.BaseViewHolder
import com.ribsky.bot.databinding.ItemChatTextBotBinding
import com.ribsky.bot.databinding.ItemChatTextUserBinding
import com.ribsky.bot.model.ChatModel
import com.ribsky.common.R.layout as commonLayout
import com.ribsky.common.databinding.ItemChatTypingBinding
import com.ribsky.common.ui.chat.BubbleAdapter
import com.ribsky.common.ui.recycler.inflateItem
import com.ribsky.common.ui.recycler.itemCallback

class ChatAdapter(
    private val photo: String,
    private val callback: OnChatClickListener,
) : BubbleAdapter<ChatModel, BaseViewHolder<ChatModel>>(
    itemCallback({ it.id }, { it.id }),
    { it is ChatTextLoadingViewHolder }
) {

    fun interface OnChatClickListener {
        fun onTextClick(text: String, id: Int)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder<ChatModel> =
        when (viewType) {
            R.layout.item_chat_text_user -> ChatTextFromUserViewHolder(parent.inflateItem(ItemChatTextUserBinding::inflate))
            R.layout.item_chat_text_bot -> ChatTextViewHolder(parent.inflateItem(ItemChatTextBotBinding::inflate))
            commonLayout.item_chat_typing -> ChatTextLoadingViewHolder(parent.inflateItem(ItemChatTypingBinding::inflate))
            else -> error("Unknown type")
        }

    override fun onBindViewHolder(holder: BaseViewHolder<ChatModel>, position: Int) = with(holder) {
        setUserPhoto(photo)
        isGroupStart = position == 0 ||
                getItem(position - 1) is ChatModel.User != getItem(position) is ChatModel.User
        bind(getItem(position), callback)
    }

    override fun getItemViewType(position: Int): Int = when (getItem(position)) {
        is ChatModel.User -> R.layout.item_chat_text_user
        is ChatModel.Bot -> R.layout.item_chat_text_bot
        is ChatModel.Loading -> commonLayout.item_chat_typing
        else -> error("Unknown type")
    }
}
