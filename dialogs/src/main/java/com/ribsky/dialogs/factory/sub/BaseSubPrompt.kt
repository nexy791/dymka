package com.ribsky.dialogs.factory.sub

import android.view.View
import android.widget.TextView
import androidx.viewbinding.ViewBinding
import com.ribsky.analytics.Analytics
import com.ribsky.billing.BillingState
import com.ribsky.common.alias.Inflate
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatHours

abstract class BaseSubPrompt<VB : ViewBinding>(
    inflate: Inflate<VB>,
    private val state: BillingState?,
    private val positiveButtonCallback: () -> Unit,
) : BaseSheet<VB>(inflate) {

    protected fun init(event: Analytics.Event, btnNo: View, btnBuy: View, chip: TextView) {
        Analytics.logEvent(event)
        btnNo.onTap { dismiss() }
        btnBuy.onTap { buy() }
        chip.onTap { buy() }
        chip.text = when (state) {
            is BillingState.Discount -> "\uD83C\uDF81 Знижка до ${state.date}"
            is BillingState.Infinite -> "\uD83C\uDF81 Знижка Назавжди ∞"
            is BillingState.WelcomeDiscount -> "\uD83C\uDF81 Залишилось: ${state.date.formatHours()}"
            is BillingState.NoDiscount, null -> "\uD83D\uDCF8 Знижка за сторіз"
        }
    }

    private fun buy() {
        positiveButtonCallback.invoke()
        dismiss()
    }
}
