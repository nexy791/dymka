package com.ribsky.tests.adapter.test

import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.common.ui.recycler.inflateItem
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.tests.R
import com.ribsky.tests.databinding.ItemTestBinding
import com.ribsky.tests.databinding.ItemTestShelfBinding
import com.ribsky.tests.model.TestModel
import com.ribsky.tests.model.TestsItem

class TestsAdapter(private val onClick: (TestModel) -> Unit) :
    ListAdapter<TestsItem, RecyclerView.ViewHolder>(
        itemCallback<TestsItem>(
            id = {
                when (it) {
                    is TestsItem.Shelf -> it.shelf
                    is TestsItem.Test -> it.test.id
                }
            },
            // The tile stays the same, so it does not blink after a test
            payload = { _, _ -> Unit }
        )
    ) {

    /** The ids of the tests that work without the internet. */
    var downloaded: Set<String> = emptySet()
        set(value) {
            val changed = (value - field) + (field - value)
            field = value
            currentList.forEachIndexed { index, item ->
                if (item is TestsItem.Test && item.test.id in changed) notifyItemChanged(index, Unit)
            }
        }

    fun isTile(position: Int): Boolean = currentList.getOrNull(position) is TestsItem.Test

    override fun getItemViewType(position: Int): Int = when (getItem(position)) {
        is TestsItem.Shelf -> R.layout.item_test_shelf
        is TestsItem.Test -> R.layout.item_test
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder =
        when (viewType) {
            R.layout.item_test_shelf -> ShelfViewHolder(parent.inflateItem(ItemTestShelfBinding::inflate))
            else -> TestViewHolder(parent.inflateItem(ItemTestBinding::inflate))
        }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is TestsItem.Shelf -> (holder as ShelfViewHolder).bind(item)
            is TestsItem.Test -> (holder as TestViewHolder).bind(item, item.test.id in downloaded, onClick)
        }
    }
}
