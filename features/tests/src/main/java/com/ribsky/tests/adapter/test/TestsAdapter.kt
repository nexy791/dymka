package com.ribsky.tests.adapter.test

import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.common.ui.recycler.inflateItem
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.tests.R
import com.ribsky.tests.databinding.ItemTestBinding
import com.ribsky.tests.databinding.ItemTestShelfBinding
import com.ribsky.tests.databinding.ItemTestTrialBinding
import com.ribsky.tests.model.TestModel
import com.ribsky.tests.model.TestsItem

class TestsAdapter(private val onClick: (TestModel) -> Unit) :
    ListAdapter<TestsItem, RecyclerView.ViewHolder>(
        itemCallback<TestsItem>(
            id = {
                when (it) {
                    is TestsItem.Trial -> it
                    is TestsItem.Shelf -> it.shelf
                    is TestsItem.Test -> it.test.id
                }
            },
            // The tile stays the same, so it does not blink after a test
            payload = { _, _ -> Unit }
        )
    ) {

    fun isTile(position: Int): Boolean = currentList.getOrNull(position) is TestsItem.Test

    override fun getItemViewType(position: Int): Int = when (getItem(position)) {
        is TestsItem.Trial -> R.layout.item_test_trial
        is TestsItem.Shelf -> R.layout.item_test_shelf
        is TestsItem.Test -> R.layout.item_test
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder =
        when (viewType) {
            R.layout.item_test_trial -> TrialViewHolder(parent.inflateItem(ItemTestTrialBinding::inflate))
            R.layout.item_test_shelf -> ShelfViewHolder(parent.inflateItem(ItemTestShelfBinding::inflate))
            else -> TestViewHolder(parent.inflateItem(ItemTestBinding::inflate))
        }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            // It has only its own text
            is TestsItem.Trial -> Unit
            is TestsItem.Shelf -> (holder as ShelfViewHolder).bind(item)
            is TestsItem.Test -> (holder as TestViewHolder).bind(item, onClick)
        }
    }

    private class TrialViewHolder(binding: ItemTestTrialBinding) : RecyclerView.ViewHolder(binding.root)
}
