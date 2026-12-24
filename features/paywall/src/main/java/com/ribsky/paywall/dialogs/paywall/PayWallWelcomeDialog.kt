package com.ribsky.paywall.dialogs.paywall

import com.ribsky.analytics.Analytics
import com.ribsky.navigation.features.PayWallNavigation
import com.ribsky.paywall.databinding.DialogPaywallWelcomeBinding

class PayWallWelcomeDialog(
    private val date: String = "",
    private val callback: PayWallNavigation.Callback? = null,
) : BasePayWallDialog<DialogPaywallWelcomeBinding>(DialogPaywallWelcomeBinding::inflate, callback) {

    override fun initViews() = with(binding) {
        start(Analytics.Event.PAYWALL_WELCOME_OPEN, konfettiView)
        date.toLongOrNull()?.let(chip2::showTimeLeft)
        initBtns(btnGetDiscount, tvLater, btnClose) { callback?.onWelcome() }
        initTop(rvCats)
    }

    companion object {

        const val TAG = "PayWallDialog"

        fun newInstance(date: String, callback: PayWallNavigation.Callback) =
            PayWallWelcomeDialog(date, callback)
    }
}
