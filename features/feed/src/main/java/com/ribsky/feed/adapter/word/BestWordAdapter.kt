package com.ribsky.feed.adapter.word

import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.domain.model.best.BaseBestWordModel
import com.ribsky.feed.databinding.ItemBestWordBinding

class BestWordAdapter(private val onClick: (id: Int) -> Unit) :
    BindingAdapter<BaseBestWordModel, ItemBestWordBinding>(
        ItemBestWordBinding::inflate,
        itemCallback({ it }, { it.title })
    ) {

    override fun ItemBestWordBinding.bind(item: BaseBestWordModel) {
        btnNext.onTap { onClick(item.id) }
        materialCardView.onTap { onClick(item.id) }
        tvTitle.text = item.title
        tvDescription.text = item.description
    }
}
