package com.ribsky.billing.client

import android.app.Activity
import com.revenuecat.purchases.models.StoreProduct

interface BillingClient {

    fun setup(activity: Activity)

    fun purchase(product: StoreProduct, callback: (Result<PurchaseState>) -> Unit)

    fun getPurchasesList(
        sku: List<String>,
        callback: (Result<List<StoreProduct>>) -> Unit,
    )

    fun getInventory(callback: (Result<List<String>>) -> Unit)

    // Called on every change, also when a pending payment is confirmed
    fun observeInventory(callback: (List<String>) -> Unit)

    fun destroy()

    fun syncPurchases(callback: (Result<Unit>) -> Unit)
    fun restorePurchases(callback: (Result<PurchaseState>) -> Unit)


}
