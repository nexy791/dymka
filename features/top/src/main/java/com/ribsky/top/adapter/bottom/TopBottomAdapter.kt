package com.ribsky.top.adapter.bottom

import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.top.databinding.ItemTopBottomBinding

/** Tells that the list is not the whole ranking. */
class TopBottomAdapter :
    BindingAdapter<Unit, ItemTopBottomBinding>(ItemTopBottomBinding::inflate, itemCallback({ it })) {

    override fun ItemTopBottomBinding.bind(item: Unit) {}
}
