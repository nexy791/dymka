package com.ribsky.tests.adapter.test

import androidx.recyclerview.widget.RecyclerView
import com.ribsky.common.utils.ext.ViewExt.Companion.formatTests
import com.ribsky.tests.databinding.ItemTestShelfBinding
import com.ribsky.tests.model.TestShelf
import com.ribsky.tests.model.TestsItem

class ShelfViewHolder(private val binding: ItemTestShelfBinding) :
    RecyclerView.ViewHolder(binding.root) {

    fun bind(item: TestsItem.Shelf) = with(binding) {
        tvTitle.text = item.shelf.title
        tvNote.text = when (item.shelf) {
            TestShelf.EXAM -> "ЗНО/НМТ"
            // The collection of all the tests is there, it is not one more test
            TestShelf.OTHER -> null
            else -> item.count.formatTests()
        }
    }
}
