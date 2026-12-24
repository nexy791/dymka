package com.ribsky.lesson.adapter.chat

import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.common.ui.chat.BubbleAnimator
import com.ribsky.lesson.adapter.chat.factory.type.TypeFactory
import com.ribsky.lesson.adapter.chat.factory.type.TypeFactoryImpl
import com.ribsky.lesson.adapter.chat.factory.viewholder.ViewHolderFactory
import com.ribsky.lesson.adapter.chat.factory.viewholder.ViewHolderFactoryImpl
import com.ribsky.lesson.adapter.chat.holder.ChatTypingViewHolder
import com.ribsky.lesson.adapter.chat.holder.base.BaseViewHolder
import com.ribsky.lesson.adapter.diff.DiffCallbackChat
import com.ribsky.lesson.model.BaseActiveItem
import com.ribsky.lesson.model.ChatModel

class ChatAdapter(
    private val photo: String,
    private val callback: OnChatClickListener,
) : ListAdapter<ChatModel, BaseViewHolder<ChatModel>>(DiffCallbackChat) {

    private val viewFactory: ViewHolderFactory = ViewHolderFactoryImpl()
    private val typeFactory: TypeFactory = TypeFactoryImpl()
    private val bubbleAnimator = BubbleAnimator { it is ChatTypingViewHolder }

    interface OnChatClickListener {
        fun onTextClick(text: String)
        fun onMistakeClick(text: String)
        fun onTestClick(test: ChatModel.Test.TestModel)

        /** False when the answer was not taken. */
        fun onChipsClick(chips: List<String>): Boolean
        fun onHintClick()
        fun onGetCatHelpClick(text: String)
    }

    fun disableActiveLastElement() {
        val position = currentList.indexOfLast { (it is BaseActiveItem) }
        if (position == -1) return
        (getItem(position) as BaseActiveItem).apply {
            isActive = false
            notifyItemChanged(position)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder<ChatModel> =
        viewFactory.createViewHolder(parent, viewType)

    override fun onBindViewHolder(holder: BaseViewHolder<ChatModel>, position: Int) = with(holder) {
        setUserPhoto(photo)
        bind(getItem(position), callback)
    }

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        recyclerView.itemAnimator = bubbleAnimator
    }

    override fun onViewAttachedToWindow(holder: BaseViewHolder<ChatModel>) =
        bubbleAnimator.onAttached(holder)

    override fun onViewDetachedFromWindow(holder: BaseViewHolder<ChatModel>) =
        bubbleAnimator.onDetached(holder)

    override fun getItemViewType(position: Int): Int = getItem(position).type(typeFactory)
}
