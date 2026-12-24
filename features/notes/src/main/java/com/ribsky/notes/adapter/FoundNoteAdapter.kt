package com.ribsky.notes.adapter

import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.notes.databinding.ItemFoundNoteBinding
import com.ribsky.notes.model.NotesTopic

class FoundNoteAdapter(private val onClick: (NotesTopic.Found) -> Unit) :
    BindingAdapter<NotesTopic.Found, ItemFoundNoteBinding>(
        ItemFoundNoteBinding::inflate,
        itemCallback({ it.note.id })
    ) {

    override fun ItemFoundNoteBinding.bind(item: NotesTopic.Found) {
        root.onTap { onClick(item) }
        tvTopic.text = item.topicName
        tvNote.text = item.note.text
    }
}
