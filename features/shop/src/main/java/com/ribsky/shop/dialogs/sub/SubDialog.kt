package com.ribsky.shop.dialogs.sub

import android.annotation.SuppressLint
import android.text.method.LinkMovementMethod
import androidx.core.text.parseAsHtml
import androidx.core.view.isGone
import com.revenuecat.purchases.models.StoreProduct
import com.revenuecat.purchases.models.googleProduct
import com.ribsky.billing.BillingState
import com.ribsky.billing.wrapper.BillingClientWrapper
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.party.Party
import com.ribsky.common.utils.party.celebrate
import com.ribsky.shop.databinding.DialogSubBinding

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
        initTexts()
    }

    private fun initParty() {
        binding.konfettiView.celebrate(Party.rain)
    }

    private fun initBtns() = with(binding) {
        val weekSub =
            if (isDiscount) BillingClientWrapper.Product.WEEKLY_LITE else BillingClientWrapper.Product.WEEKLY_FULL
        val monthSub =
            if (isDiscount) BillingClientWrapper.Product.MONTHLY_LITE else BillingClientWrapper.Product.MONTHLY_FULL
        val lifetimeSub =
            if (isDiscount) BillingClientWrapper.Product.LIFETIME_LITE else BillingClientWrapper.Product.LIFETIME_FULL
        val yearSub =
            if (isDiscount) BillingClientWrapper.Product.YEARLY_LITE else BillingClientWrapper.Product.YEARLY_FULL

        cardWeek.onTap {
            listItems.find { it.googleProduct?.productId == weekSub.sku }?.let { it1 -> setResultAndDismiss(it1) }
        }
        cardMonth.onTap {
            listItems.find { it.googleProduct?.productId == monthSub.sku }?.let { it1 -> setResultAndDismiss(it1) }
        }
        cardLifetime.onTap {
            listItems.find { it.googleProduct?.productId == lifetimeSub.sku }?.let { it1 -> setResultAndDismiss(it1) }
        }
        cardYear.onTap {
            listItems.find { it.googleProduct?.productId == yearSub.sku }?.let { it1 -> setResultAndDismiss(it1) }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun initTexts() = with(binding) {
        btnSub.isGone = isDiscount
        btnSub.onTap {
            callback?.onDiscount()
            dismiss()
        }
        textDescription.apply {
            movementMethod = LinkMovementMethod.getInstance()
            text = """
Підписка поновлюється автоматично, поки її не скасувати у налаштуваннях або в магазині.<br>
Скасування в будь-який момент<br>
«Назавжди» оплачується один раз і не поновлюється<br><br>
<a href="https://ribsky.com/dymka/privacy/?lang=uk">Політика конфіденційності</a><br><a href="https://ribsky.com/dymka/rules/?lang=uk">Правила користування</a>
            """.trimIndent().parseAsHtml()
        }


        val lifeTimePrice = listItems.firstOrNull {
            if (isDiscount) {
                it.googleProduct?.productId == BillingClientWrapper.Product.LIFETIME_LITE.sku
            } else {
                it.googleProduct?.productId == BillingClientWrapper.Product.LIFETIME_FULL.sku
            }
        }?.price?.formatted ?: ""

        val yearPrice = listItems.firstOrNull {
            if (isDiscount) {
                it.googleProduct?.productId == BillingClientWrapper.Product.YEARLY_LITE.sku
            } else {
                it.googleProduct?.productId == BillingClientWrapper.Product.YEARLY_FULL.sku
            }
        }?.price?.formatted ?: ""

        val monthPrice = listItems.firstOrNull {
            if (isDiscount) {
                it.googleProduct?.productId == BillingClientWrapper.Product.MONTHLY_LITE.sku
            } else {
                it.googleProduct?.productId == BillingClientWrapper.Product.MONTHLY_FULL.sku
            }
        }?.price?.formatted ?: ""

        val weekPrice = listItems.firstOrNull {
            if (isDiscount) {
                it.googleProduct?.productId == BillingClientWrapper.Product.WEEKLY_LITE.sku
            } else {
                it.googleProduct?.productId == BillingClientWrapper.Product.WEEKLY_FULL.sku
            }
        }?.price?.formatted ?: ""

        val lifeTimeDiscountSuffix =
            if (isDiscount) "<s>" + listItems.firstOrNull {
                it.googleProduct?.productId == BillingClientWrapper.Product.LIFETIME_FULL.sku
            }?.price?.formatted + "</s>" else ""

        val yearDiscountSuffix =
            if (isDiscount) "<s>" + listItems.firstOrNull {
                it.googleProduct?.productId == BillingClientWrapper.Product.YEARLY_FULL.sku
            }?.price?.formatted + "</s>" else ""

        val monthDiscountSuffix =
            if (isDiscount) "<s>" + listItems.firstOrNull {
                it.googleProduct?.productId == BillingClientWrapper.Product.MONTHLY_FULL.sku
            }?.price?.formatted + "</s>" else ""

        val weekDiscountSuffix =
            if (isDiscount) "<s>" + listItems.firstOrNull {
                it.googleProduct?.productId == BillingClientWrapper.Product.WEEKLY_FULL.sku
            }?.price?.formatted + "</s>" else ""

        tvLifetime.text = "$lifeTimeDiscountSuffix $lifeTimePrice один раз".parseAsHtml()
        tvYear.text = "$yearDiscountSuffix $yearPrice на рік".parseAsHtml()
        tvMonth.text = "$monthDiscountSuffix $monthPrice на місяць".parseAsHtml()
        tvWeek.text = "$weekDiscountSuffix $weekPrice на тиждень".parseAsHtml()

    }

    private fun setResultAndDismiss(product: StoreProduct) {
        callback?.onResult(product)
        dismiss()
    }

    override fun clear() {
    }

    companion object {
        fun newInstance(
            isDiscount: BillingState?,
            list: List<StoreProduct>,
            callback: Callback,
        ) = SubDialog(callback, list, isDiscount)
    }

    override fun initObserves() {
    }
}
