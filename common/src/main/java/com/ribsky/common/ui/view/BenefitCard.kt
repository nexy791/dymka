package com.ribsky.common.ui.view

import android.util.AttributeSet
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.content.withStyledAttributes
import com.ribsky.common.R

/** Fills the card of one advantage of the subscription with the attributes from the layout. */
fun FrameLayout.showBenefit(
    attrs: AttributeSet?,
    tvTitle: TextView,
    tvDescription: TextView,
    tvIcon: TextView,
    background: View,
) = context.withStyledAttributes(attrs, R.styleable.ItemShop) {
    tvTitle.text = getString(R.styleable.ItemShop_shopTitle)
    tvDescription.text = getString(R.styleable.ItemShop_shopDescription)
    tvIcon.text = getString(R.styleable.ItemShop_shopIcon)
    background.setBackgroundColor(getColor(R.styleable.ItemShop_shopColor, 0))
}
