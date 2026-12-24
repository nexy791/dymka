package com.ribsky.dialogs.factory.sub

import com.ribsky.analytics.Analytics
import com.ribsky.billing.BillingState
import com.ribsky.dialogs.databinding.DialogPickPremWelcomeBinding

class SubPromptWelcomeFactory(
    state: BillingState? = null,
    positiveButtonCallback: () -> Unit = {},
    private val description: String? = null,
) : BaseSubPrompt<DialogPickPremWelcomeBinding>(DialogPickPremWelcomeBinding::inflate, state, positiveButtonCallback) {

    override fun initViews() = with(binding) {
        description?.let { tvDescription.text = it }
        init(Analytics.Event.PREMIUM_OPEN_DIALOG_WELCOME, btnNo, btnBuy, chip)
    }
}
