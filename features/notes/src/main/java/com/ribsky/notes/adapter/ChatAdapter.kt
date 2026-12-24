package com.ribsky.notes.adapter

import androidx.core.text.parseAsHtml
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.domain.model.note.BaseNoteModel
import com.ribsky.notes.databinding.ItemChatTextBinding

class ChatAdapter(private val onClick: (text: String, id: Int) -> Unit) :
    BindingAdapter<BaseNoteModel, ItemChatTextBinding>(
        ItemChatTextBinding::inflate,
        itemCallback({ it.id }, { it.id })
    ) {

    override fun ItemChatTextBinding.bind(item: BaseNoteModel) {
        text.text = item.text.parseAsHtml()
        root.onTap { onClick(item.text, item.id) }
    }
}
