package com.ribsky.feed.adapter.promo

import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.ResourceExt.Companion.toColor
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.domain.model.promo.BasePromoModel
import com.ribsky.feed.databinding.ItemPromoBinding

class PromoAdapter(private val onClick: (link: String) -> Unit) :
    BindingAdapter<BasePromoModel, ItemPromoBinding>(
        ItemPromoBinding::inflate,
        itemCallback({ it }, { it.title })
    ) {

    override fun ItemPromoBinding.bind(item: BasePromoModel) {
        root.onTap { onClick(item.link) }
        materialCardView.setCardBackgroundColor(item.background.toColor())
        tvTitle.apply {
            text = item.title
            setTextColor(item.color.toColor())
        }
        tvDescription.apply {
            text = item.description
            setTextColor(item.color.toColor())
            alpha = 0.7f
        }
    }
}
