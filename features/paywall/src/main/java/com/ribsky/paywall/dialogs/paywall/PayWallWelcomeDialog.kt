package com.ribsky.paywall.dialogs.paywall

import android.annotation.SuppressLint
import com.ribsky.analytics.Analytics
import com.ribsky.common.utils.ext.ViewExt.Companion.formatHours
import com.ribsky.navigation.features.PayWallNavigation
import com.ribsky.paywall.databinding.DialogPaywallWelcomeBinding

class PayWallWelcomeDialog(
    private val date: String = "",
    private val callback: PayWallNavigation.Callback? = null,
) : BasePayWallDialog<DialogPaywallWelcomeBinding>(DialogPaywallWelcomeBinding::inflate, callback) {

    @SuppressLint("SetTextI18n")
    override fun initViews() = with(binding) {
        start(Analytics.Event.PAYWALL_WELCOME_OPEN, konfettiView)
        chip2.text = "⏳ Залишилось: ${date.formatHours()}"
        initBtns(btnGetDiscount, tvLater, btnClose) { callback?.onWelcome() }
        initTop(rvCats)
    }

    companion object {

        const val TAG = "PayWallDialog"

        fun newInstance(date: String, callback: PayWallNavigation.Callback) =
            PayWallWelcomeDialog(date, callback)
    }
}
