package com.ribsky.paywall.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import com.ribsky.common.ui.view.showBenefit
import com.ribsky.paywall.databinding.ItemPaywallBinding

class ItemPaywallView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : FrameLayout(context, attrs, defStyleAttr) {

    init {
        with(ItemPaywallBinding.inflate(LayoutInflater.from(context), this, true)) {
            showBenefit(attrs, tvTitle, tvDesc, imageViewIcon, imageViewBg)
        }
    }
}
