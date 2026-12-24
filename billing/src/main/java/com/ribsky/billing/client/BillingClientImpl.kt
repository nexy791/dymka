package com.ribsky.billing.client

import android.app.Activity
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.PurchaseParams
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesErrorCode
import com.revenuecat.purchases.getCustomerInfoWith
import com.revenuecat.purchases.getProductsWith
import com.revenuecat.purchases.interfaces.UpdatedCustomerInfoListener
import com.revenuecat.purchases.models.StoreProduct
import com.revenuecat.purchases.purchaseWith
import com.revenuecat.purchases.restorePurchasesWith
import com.revenuecat.purchases.syncPurchasesWith

class BillingClientImpl : BillingClient {

    private var activity: Activity? = null

    override fun setup(activity: Activity) {
        this.activity = activity
    }

    override fun purchase(product: StoreProduct, callback: (Result<PurchaseState>) -> Unit) {
        if (activity != null) {
            Purchases.sharedInstance.purchaseWith(
                PurchaseParams.Builder(activity!!, product).build(),
                onError = { error, userCancelled ->
                    when {
                        userCancelled -> callback(Result.success(PurchaseState.CANCELLED))
                        error.code == PurchasesErrorCode.PaymentPendingError ->
                            callback(Result.success(PurchaseState.PENDING))

                        error.code == PurchasesErrorCode.ProductAlreadyPurchasedError -> restoreOwned(callback)

                        else -> callback(Result.failure(Throwable(error.message)))
                    }
                },
                onSuccess = { _, customerInfo ->
                    callback(Result.success(customerInfo.toState()))
                }
            )
        } else {
            callback(Result.failure(Throwable("Activity is null")))
        }
    }

    // It was bought with another account of the app or has not reached the server yet
    private fun restoreOwned(callback: (Result<PurchaseState>) -> Unit) = restorePurchases { result ->
        val isActive = result.getOrNull() == PurchaseState.ACTIVE
        callback(Result.success(if (isActive) PurchaseState.ACTIVE else PurchaseState.OWNED))
    }

    override fun getPurchasesList(
        sku: List<String>,
        callback: (Result<List<StoreProduct>>) -> Unit,
    ) {
        Purchases.sharedInstance.getProductsWith(sku,
            onError = { callback(Result.failure(Throwable(it.message))) },
            onGetStoreProducts = { callback(Result.success(it)) }
        )
    }

    override fun getInventory(callback: (Result<List<String>>) -> Unit) {
        Purchases.sharedInstance.getCustomerInfoWith(
            onError = {
                callback.invoke(Result.failure(Throwable(it.message)))
            },
            onSuccess = {
                callback.invoke(Result.success(it.toProductIds()))
            })
    }

    override fun observeInventory(callback: (List<String>) -> Unit) {
        Purchases.sharedInstance.updatedCustomerInfoListener =
            UpdatedCustomerInfoListener { callback(it.toProductIds()) }
    }

    override fun destroy() {
        activity = null
    }

    private fun CustomerInfo.toProductIds() = entitlements.active.values.map { it.productIdentifier }

    private fun CustomerInfo.toState() =
        if (entitlements.active.isNotEmpty()) PurchaseState.ACTIVE else PurchaseState.INACTIVE

    override fun restorePurchases(callback: (Result<PurchaseState>) -> Unit) {
        Purchases.sharedInstance.restorePurchasesWith(
            onSuccess = {
                callback(Result.success(it.toState()))
            },
            onError = { error ->
                callback(Result.failure(Throwable(error.message)))
            }
        )
    }

    override fun syncPurchases(callback: (Result<Unit>) -> Unit) {
        Purchases.sharedInstance.syncPurchasesWith(
            onSuccess = {
                callback(Result.success(Unit))
            },
            onError = { error ->
                callback(Result.failure(Throwable(error.message)))
            }
        )
    }

}
