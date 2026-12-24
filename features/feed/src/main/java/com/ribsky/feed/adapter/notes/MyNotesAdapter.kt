package com.ribsky.feed.adapter.notes

import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatNotes
import com.ribsky.feed.databinding.ItemMyNotesBinding

/** One card that leads to the notes of all topics. The item is the number of the notes. */
class MyNotesAdapter(private val onClick: () -> Unit) :
    BindingAdapter<Int, ItemMyNotesBinding>(ItemMyNotesBinding::inflate, itemCallback({})) {

    override fun ItemMyNotesBinding.bind(item: Int) {
        root.onTap { onClick() }
        tvDescription.text = if (item > 0) item.formatNotes() else "Записи з уроків в одному місці"
    }
}
