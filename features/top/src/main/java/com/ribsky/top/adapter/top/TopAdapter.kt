package com.ribsky.top.adapter.top

import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatUserName
import com.ribsky.top.databinding.ItemTopBinding
import com.ribsky.top.model.TopModel

class TopAdapter(private val onClick: (id: Int) -> Unit) :
    BindingAdapter<TopModel, ItemTopBinding>(ItemTopBinding::inflate, topCallback) {

    override fun ItemTopBinding.bind(item: TopModel) {
        topView.apply {
            onTap { onClick(item.id) }
            showUser(item.name.formatUserName(item.hasPrem), item.image, item.value, item.type.icon)
            setPlace(item.position)
        }
        root.onTap { onClick(item.id) }
    }
}

internal val topCallback = itemCallback<TopModel>({ it }, { it.position })
