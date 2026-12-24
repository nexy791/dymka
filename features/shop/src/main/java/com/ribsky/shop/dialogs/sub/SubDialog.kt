package com.ribsky.shop.dialogs.sub

import android.annotation.SuppressLint
import android.view.View
import android.widget.TextView
import androidx.core.text.parseAsHtml
import androidx.core.view.isGone
import com.revenuecat.purchases.models.StoreProduct
import com.revenuecat.purchases.models.googleProduct
import com.ribsky.billing.BillingState
import com.ribsky.billing.wrapper.BillingClientWrapper.Product
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.party.Party
import com.ribsky.common.utils.party.celebrate
import com.ribsky.shop.databinding.DialogSubBinding
import com.ribsky.shop.utils.showSubscriptionTerms

class SubDialog(
    private val callback: Callback? = null,
    private val listItems: List<StoreProduct> = listOf(),
    private val discount: BillingState? = null,
) : BaseSheet<DialogSubBinding>(DialogSubBinding::inflate) {

    interface Callback {
        fun onResult(product: StoreProduct)
        fun onDiscount()
    }

    private val isDiscount = discount is BillingState.Discount ||
        discount is BillingState.WelcomeDiscount ||
        discount is BillingState.Infinite

    @SuppressLint("SetTextI18n")
    override fun initViews() = with(binding) {
        if (callback == null) {
            dismiss()
            return@with
        }
        initParty()
        initBtns()
        textDescription.showSubscriptionTerms()
    }

    private fun initParty() {
        binding.konfettiView.celebrate(Party.rain)
    }

    private fun initBtns() = with(binding) {
        initCard(cardWeek, tvWeek, Product.WEEKLY_LITE, Product.WEEKLY_FULL, "на тиждень")
        initCard(cardMonth, tvMonth, Product.MONTHLY_LITE, Product.MONTHLY_FULL, "на місяць")
        initCard(cardYear, tvYear, Product.YEARLY_LITE, Product.YEARLY_FULL, "на рік")
        initCard(cardLifetime, tvLifetime, Product.LIFETIME_LITE, Product.LIFETIME_FULL, "один раз")
        btnSub.isGone = isDiscount
        btnSub.onTap {
            callback?.onDiscount()
            dismiss()
        }
    }

    /** With the discount [lite] is sold and the price of [full] is crossed out. */
    @SuppressLint("SetTextI18n")
    private fun initCard(card: View, tvPrice: TextView, lite: Product, full: Product, period: String) {
        val product = if (isDiscount) lite else full
        // The prices may come after the dialog has opened
        card.onTap { findItem(product)?.let(::setResultAndDismiss) }
        val oldPrice = if (isDiscount) "<s>${findItem(full)?.price?.formatted}</s>" else ""
        val price = findItem(product)?.price?.formatted.orEmpty()
        tvPrice.text = "$oldPrice $price $period".parseAsHtml()
    }

    private fun findItem(product: Product) =
        listItems.find { it.googleProduct?.productId == product.sku }

    private fun setResultAndDismiss(product: StoreProduct) {
        callback?.onResult(product)
        dismiss()
    }

    companion object {
        fun newInstance(
            isDiscount: BillingState?,
            list: List<StoreProduct>,
            callback: Callback,
        ) = SubDialog(callback, list, isDiscount)
    }
}
