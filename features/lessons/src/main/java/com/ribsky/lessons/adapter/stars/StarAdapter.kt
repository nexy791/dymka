package com.ribsky.lessons.adapter.stars

import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.lessons.databinding.ItemStarsBinding
import com.ribsky.lessons.model.StarModel

class StarAdapter(private val onClick: (StarModel) -> Unit) :
    BindingAdapter<StarModel, ItemStarsBinding>(ItemStarsBinding::inflate, itemCallback({})) {

    override fun ItemStarsBinding.bind(item: StarModel) {
        root.onTap { onClick(item) }
        btnTrade.onTap { onClick(item) }
        tvCoins.text = "${item.stars}/${item.allStars}"
    }
}
