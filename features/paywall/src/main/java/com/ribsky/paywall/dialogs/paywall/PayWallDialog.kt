package com.ribsky.paywall.dialogs.paywall

import android.annotation.SuppressLint
import androidx.core.view.isVisible
import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonDrawable
import com.ribsky.navigation.features.PayWallNavigation
import com.ribsky.paywall.databinding.DialogPaywallBinding

class PayWallDialog(
    private val date: String = "",
    private val callback: PayWallNavigation.Callback? = null,
) : BasePayWallDialog<DialogPaywallBinding>(DialogPaywallBinding::inflate, callback) {

    @SuppressLint("SetTextI18n")
    override fun initViews() = with(binding) {
        start(Analytics.Event.PAYWALL_OPEN, konfettiView)
        if (date.isNotEmpty()) chip2.text = "⏳ $date" else showFullPrice()
        initBtns(btnGetDiscount, tvLater, btnClose) { callback?.onDiscount() }
        initTop(rvCats)
    }

    @SuppressLint("SetTextI18n")
    private fun showFullPrice() = with(binding) {
        chip.isVisible = false
        chip2.isVisible = false
        imageView2.setImageResource(commonDrawable.cat_book)
        materialTextView2.text = "Більше можливостей із підпискою"
        materialTextView3.text = "Підписка dymka відкриває такі переваги:"
        btnGetDiscount.text = "Переглянути підписки"
    }

    companion object {

        const val TAG = "PayWallDialog"

        fun newInstance(date: String, callback: PayWallNavigation.Callback) =
            PayWallDialog(date, callback)
    }
}
