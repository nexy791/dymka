package com.ribsky.feed.adapter.title

import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.feed.databinding.ItemTasksTitleBinding

/** The title over the goal and the topics. */
class TasksTitleAdapter :
    BindingAdapter<Unit, ItemTasksTitleBinding>(ItemTasksTitleBinding::inflate, itemCallback({})) {

    init {
        submitList(listOf(Unit))
    }

    override fun ItemTasksTitleBinding.bind(item: Unit) = Unit
}
