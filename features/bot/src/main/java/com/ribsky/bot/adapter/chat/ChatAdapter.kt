package com.ribsky.bot.adapter.chat

import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.bot.R
import com.ribsky.bot.adapter.chat.diff.DiffCallbackChat
import com.ribsky.bot.adapter.chat.holder.ChatTextFromUserViewHolder
import com.ribsky.bot.adapter.chat.holder.ChatTextLoadingViewHolder
import com.ribsky.bot.adapter.chat.holder.ChatTextViewHolder
import com.ribsky.bot.adapter.chat.holder.base.BaseViewHolder
import com.ribsky.bot.model.ChatModel
import com.ribsky.common.R.layout as commonLayout
import com.ribsky.common.ui.chat.BubbleAnimator

class ChatAdapter(
    private val photo: String,
    private val callback: OnChatClickListener,
) : ListAdapter<ChatModel, BaseViewHolder<ChatModel>>(DiffCallbackChat) {

    private val bubbleAnimator = BubbleAnimator { it is ChatTextLoadingViewHolder }

    fun interface OnChatClickListener {
        fun onTextClick(text: String, id: Int)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder<ChatModel> =
        when (viewType) {
            R.layout.item_chat_text_user -> ChatTextFromUserViewHolder.create(parent)
            R.layout.item_chat_text_bot -> ChatTextViewHolder.create(parent)
            commonLayout.item_chat_typing -> ChatTextLoadingViewHolder.create(parent)
            else -> error("Unknown type")
        }

    override fun onBindViewHolder(holder: BaseViewHolder<ChatModel>, position: Int) = with(holder) {
        setUserPhoto(photo)
        isGroupStart = position == 0 ||
                getItem(position - 1) is ChatModel.User != getItem(position) is ChatModel.User
        bind(getItem(position), callback)
    }

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        recyclerView.itemAnimator = bubbleAnimator
    }

    override fun onViewAttachedToWindow(holder: BaseViewHolder<ChatModel>) =
        bubbleAnimator.onAttached(holder)

    override fun onViewDetachedFromWindow(holder: BaseViewHolder<ChatModel>) =
        bubbleAnimator.onDetached(holder)

    override fun getItemViewType(position: Int): Int = when (getItem(position)) {
        is ChatModel.User -> R.layout.item_chat_text_user
        is ChatModel.Bot -> R.layout.item_chat_text_bot
        is ChatModel.Loading -> commonLayout.item_chat_typing
        else -> error("Unknown type")
    }
}
