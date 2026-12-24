package com.ribsky.lessons.adapter.notes

import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.lessons.databinding.ItemNotesBinding

class NotesAdapter(private val onClick: () -> Unit) :
    BindingAdapter<Unit, ItemNotesBinding>(ItemNotesBinding::inflate, itemCallback({ it })) {

    override fun ItemNotesBinding.bind(item: Unit) {
        root.onTap { onClick() }
    }
}
