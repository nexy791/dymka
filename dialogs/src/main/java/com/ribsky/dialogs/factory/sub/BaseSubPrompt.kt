package com.ribsky.dialogs.factory.sub

import android.view.View
import androidx.viewbinding.ViewBinding
import com.ribsky.analytics.Analytics
import com.ribsky.billing.BillingState
import com.ribsky.common.alias.Inflate
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.ui.prem.DiscountChip
import com.ribsky.common.utils.ext.TapExt.Companion.onTap

abstract class BaseSubPrompt<VB : ViewBinding>(
    inflate: Inflate<VB>,
    private val state: BillingState?,
    private val positiveButtonCallback: () -> Unit,
) : BaseSheet<VB>(inflate) {

    protected fun init(event: Analytics.Event, btnNo: View, btnBuy: View, chip: DiscountChip) {
        Analytics.logEvent(event)
        btnNo.onTap { dismiss() }
        btnBuy.onTap { buy() }
        chip.onTap { buy() }
        chip.show(state)
    }

    private fun buy() {
        positiveButtonCallback.invoke()
        dismiss()
    }
}
