package com.ribsky.dialogs.factory.sub

import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.ribsky.billing.BillingState

class SubPrompt {

    companion object {

        /** @param description instead of the usual text */
        fun navigateSub(
            billingState: BillingState?,
            description: String? = null,
            callback: () -> Unit,
        ): BottomSheetDialogFragment {
            return when (billingState) {
                is BillingState.WelcomeDiscount -> SubPromptWelcomeFactory(billingState, callback, description)
                else -> SubPromptFactory(billingState, callback, description)
            }
        }
    }

}