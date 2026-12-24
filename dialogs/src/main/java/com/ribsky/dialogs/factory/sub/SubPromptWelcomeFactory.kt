package com.ribsky.dialogs.factory.sub

import com.ribsky.analytics.Analytics
import com.ribsky.billing.BillingState
import com.ribsky.dialogs.databinding.DialogPickPremWelcomeBinding

class SubPromptWelcomeFactory(
    state: BillingState? = null,
    positiveButtonCallback: () -> Unit = {},
) : BaseSubPrompt<DialogPickPremWelcomeBinding>(DialogPickPremWelcomeBinding::inflate, state, positiveButtonCallback) {

    override fun initViews() = with(binding) {
        init(Analytics.Event.PREMIUM_OPEN_DIALOG_WELCOME, btnNo, btnBuy, chip)
    }
}
