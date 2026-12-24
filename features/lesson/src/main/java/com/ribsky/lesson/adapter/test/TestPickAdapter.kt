package com.ribsky.lesson.adapter.test

import androidx.core.text.parseAsHtml
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.updateSpokenStress
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.lesson.databinding.ItemChatTestPickBinding
import com.ribsky.lesson.model.ChatModel

class TestPickAdapter(private val onClick: (ChatModel.Test.TestModel) -> Unit) :
    BindingAdapter<ChatModel.Test.TestModel, ItemChatTestPickBinding>(
        ItemChatTestPickBinding::inflate,
        itemCallback({ it }, { it.text })
    ) {

    override fun ItemChatTestPickBinding.bind(item: ChatModel.Test.TestModel) {
        // The checked answer has its own sound
        root.onTap(sound = null) { onClick(item) }
        tvTitle.text = item.text.parseAsHtml()
        tvTitle.updateSpokenStress()
    }
}
