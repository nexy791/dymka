package com.ribsky.shop.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import com.ribsky.common.ui.view.showBenefit
import com.ribsky.shop.databinding.ItemShopBinding

class ItemShopView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : FrameLayout(context, attrs, defStyleAttr) {

    init {
        with(ItemShopBinding.inflate(LayoutInflater.from(context), this, true)) {
            showBenefit(attrs, tvTitle, tvDesc, imageViewIcon, imageViewBg)
        }
    }
}
