package com.ribsky.lesson.adapter.chat

import android.view.ViewGroup
import com.ribsky.common.ui.chat.BubbleAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.lesson.adapter.chat.factory.type.TypeFactory
import com.ribsky.lesson.adapter.chat.factory.type.TypeFactoryImpl
import com.ribsky.lesson.adapter.chat.factory.viewholder.ViewHolderFactory
import com.ribsky.lesson.adapter.chat.factory.viewholder.ViewHolderFactoryImpl
import com.ribsky.lesson.adapter.chat.holder.ChatTypingViewHolder
import com.ribsky.lesson.adapter.chat.holder.base.BaseViewHolder
import com.ribsky.lesson.model.BaseActiveItem
import com.ribsky.lesson.model.ChatModel

class ChatAdapter(
    private val photo: String,
    private val callback: OnChatClickListener,
) : BubbleAdapter<ChatModel, BaseViewHolder<ChatModel>>(
    itemCallback({ it.id }, { it.id to it.state }),
    { it is ChatTypingViewHolder }
) {

    private val viewFactory: ViewHolderFactory = ViewHolderFactoryImpl()
    private val typeFactory: TypeFactory = TypeFactoryImpl()
    interface OnChatClickListener {
        fun onTextClick(text: String)
        fun onMistakeClick(text: String)
        fun onTestClick(test: ChatModel.Test.TestModel)

        /** False when the answer was not taken. */
        fun onChipsClick(chips: List<String>): Boolean
        fun onHintClick()
        fun onGetCatHelpClick(task: String, answers: List<String>, correct: String)
        fun onRestartClick()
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

    override fun getItemViewType(position: Int): Int = getItem(position).type(typeFactory)
}
