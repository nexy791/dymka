package com.ribsky.billing.wrapper

import android.app.Activity
import com.revenuecat.purchases.models.StoreProduct
import com.ribsky.billing.client.PurchaseState

interface BillingClientWrapper {

    enum class Product(val sku: String) {
        WEEKLY("dymka_week"), MONTHLY("dymka_month"), LIFETIME("dymka_lifetime"),
        WEEKLY_FULL("dymka_week_full"), MONTHLY_FULL("dymka_month_full"), YEARLY_FULL("dymka_year_full"), LIFETIME_FULL(
            "dymka_lifetime_full"
        ),
        WEEKLY_LITE("dymka_week_lite"), MONTHLY_LITE("dymka_month_lite"), YEARLY_LITE("dymka_year_lite"), LIFETIME_LITE(
            "dymka_lifetime_lite"
        ),
        PROMO("dymka_promo");

        companion object {
            fun fromSku(sku: String): Product? {
                return values().firstOrNull { it.sku == sku }
            }
        }
    }

    fun setup(activity: Activity)

    fun purchase(product: StoreProduct, callback: (Result<PurchaseState>) -> Unit)

    fun getPurchasesList(callback: (Result<List<StoreProduct>>) -> Unit)

    fun getInventory(callback: (Result<List<Product>>) -> Unit)

    fun restorePurchases(callback: (Result<PurchaseState>) -> Unit)

    fun destroy()
}
