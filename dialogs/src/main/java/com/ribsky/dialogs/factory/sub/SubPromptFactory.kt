package com.ribsky.dialogs.factory.sub

import com.ribsky.analytics.Analytics
import com.ribsky.billing.BillingState
import com.ribsky.dialogs.databinding.DialogPickPremBinding

class SubPromptFactory(
    state: BillingState? = null,
    positiveButtonCallback: () -> Unit = {},
    private val description: String? = null,
) : BaseSubPrompt<DialogPickPremBinding>(DialogPickPremBinding::inflate, state, positiveButtonCallback) {

    override fun initViews() = with(binding) {
        description?.let { tvDescription.text = it }
        init(Analytics.Event.PREMIUM_OPEN_DIALOG, btnNo, btnBuy, chip)
    }
}
