package com.ribsky.lesson.adapter.chat.holder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.text.parseAsHtml
import androidx.recyclerview.widget.LinearLayoutManager
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.updateSpokenStress
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.lesson.adapter.chat.ChatAdapter
import com.ribsky.lesson.adapter.chat.holder.base.BaseViewHolder
import com.ribsky.lesson.adapter.test.TestPickAdapter
import com.ribsky.lesson.databinding.ItemChatTestBinding
import com.ribsky.lesson.model.ChatModel
import com.ribsky.lesson.utils.CatQuestion

class ChatTestHolderView(private val binding: ItemChatTestBinding) :
    BaseViewHolder<ChatModel.Test>(binding) {

    private var onPick: (ChatModel.Test.TestModel) -> Unit = {}
    private val adapter = TestPickAdapter { item, _ -> onPick(item) }

    init {
        binding.recyclerView.layoutManager = LinearLayoutManager(binding.root.context)
        binding.recyclerView.adapter = adapter
        // The answers of another test take their place at once
        binding.recyclerView.itemAnimator = null
    }

    override fun bind(
        item: ChatModel.Test,
        callback: ChatAdapter.OnChatClickListener,
    ): Unit = with(binding) {
        textView.text = item.text.parseAsHtml()
        textView.updateSpokenStress()

        onPick = { if (item.isActive) callback.onTestClick(it) }
        if (adapter.currentList != item.testModel) {
            // An empty list is filled at once, two lists are compared in the background
            adapter.submitList(null)
            adapter.submitList(item.testModel)
        }

        btnGetHelp.onTap {
            callback.onGetCatHelpClick(CatQuestion.create(item.text.parseAsHtml(), item.testModel.map { it.text }))
        }
    }

    companion object {
        fun create(parent: ViewGroup): ChatTestHolderView {
            val binding = ItemChatTestBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return ChatTestHolderView(binding)
        }
    }
}
