package com.ribsky.billing.manager

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.ribsky.billing.wrapper.BillingClientWrapper
import com.ribsky.core.storage.Storage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

class SubMangerImpl(
    private val storage: Storage,
) : SubManager {

    companion object {
        private val TAG = booleanPreferencesKey("SUB_KEY")
        private val TAG_SKU = stringPreferencesKey("SUB_KEY_SKU")
        private val TAG_REVIEW_CODE = stringPreferencesKey("SUB_KEY_REVIEW_CODE")
        private val TAG_DISCOUNT = booleanPreferencesKey("SUB_KEY_DISCOUNT")
        private val TAG_SUB_WAS_RESTORED = booleanPreferencesKey("SUB_KEY_SUB_WAS_RESTORED")
        private val TAG_PAYWALL_TIME = longPreferencesKey("SUB_KEY_PAYWALL_TIME")
        private val TAG_WELCOME_DISCOUNT_TIME = longPreferencesKey("SUB_KEY_WELCOME_DISCOUNT_TIME")
        private val TAG_FULL_PRICE_SEEN = booleanPreferencesKey("SUB_KEY_FULL_PRICE_SEEN")
        private val TAG_FIRST_PAYWALL = booleanPreferencesKey("SUB_KEY_FIRST_PAYWALL")
        private val PAYWALL_INTERVAL = TimeUnit.DAYS.toMillis(7)
        private const val REGISTER_DISCOUNT_HOURS = 36
        private const val WELCOME_DISCOUNT_HOURS = 24
        private val HOUR = TimeUnit.HOURS.toMillis(1)
    }

    // The store is asked at every start and knows nothing about the code, so the code is kept apart
    override fun isSub(): Boolean = storage[TAG] == true || reviewCodeHash != null

    override fun observeSub(): Flow<Boolean> = storage.observe(TAG).map { it == true }

    override fun saveSub(isSub: Boolean) {
        storage[TAG] = isSub
        if (isSub) saveFullPriceSeen(false)
    }

    override var reviewCodeHash: String?
        get() = storage[TAG_REVIEW_CODE]
        set(value) {
            storage[TAG_REVIEW_CODE] = value
            if (value != null) saveFullPriceSeen(false)
        }

    override fun checkReviewCode(currentHash: String) {
        if (reviewCodeHash != null && reviewCodeHash != currentHash) reviewCodeHash = null
    }

    override fun getSku(): BillingClientWrapper.Product? =
        storage[TAG_SKU]?.let {
            BillingClientWrapper.Product.fromSku(it)
        }

    override fun updateSku(sku: BillingClientWrapper.Product?) {
        storage[TAG_SKU] = sku?.sku
    }

    override fun saveDiscountState(isDiscount: Boolean) {
        storage[TAG_DISCOUNT] = isDiscount
    }

    override fun isDiscount(): Boolean {
        return storage[TAG_DISCOUNT] ?: false
    }

    override fun isSubWasRestored(): Boolean =
        storage[TAG_SUB_WAS_RESTORED] ?: false


    override fun saveSubWasRestored(isSubWasRestored: Boolean) {
        storage[TAG_SUB_WAS_RESTORED] = isSubWasRestored
    }

    // A clock moved back must not hide the paywall for good
    override fun isPayWallAllowed(): Boolean {
        val passed = System.currentTimeMillis() - (storage[TAG_PAYWALL_TIME] ?: 0)
        return passed !in 0 until PAYWALL_INTERVAL
    }

    override fun savePayWallShown() {
        storage[TAG_PAYWALL_TIME] = System.currentTimeMillis()
    }

    override var welcomeDiscountTime: Long
        get() = storage[TAG_WELCOME_DISCOUNT_TIME] ?: 0
        set(value) {
            storage[TAG_WELCOME_DISCOUNT_TIME] = value
        }

    override fun getWelcomeDiscountHours(registerTime: Long): Int? = listOfNotNull(
        getHoursLeft(registerTime, REGISTER_DISCOUNT_HOURS),
        getHoursLeft(welcomeDiscountTime, WELCOME_DISCOUNT_HOURS)
    ).maxOrNull()

    private fun getHoursLeft(start: Long, hours: Int): Int? {
        // The registration time comes from the server, the clock of the phone can be a bit behind
        val passed = System.currentTimeMillis() - start
        if (passed !in -HOUR until hours * HOUR) return null
        return hours - (passed.coerceAtLeast(0) / HOUR).toInt()
    }

    override fun startWelcomeDiscount() {
        if (welcomeDiscountTime == 0L) welcomeDiscountTime = System.currentTimeMillis()
    }

    override fun takeFirstPayWall(): Boolean {
        if (storage[TAG_FIRST_PAYWALL] == true) return false
        storage[TAG_FIRST_PAYWALL] = true
        return true
    }

    override fun isFullPriceSeen(): Boolean =
        welcomeDiscountTime == 0L && storage[TAG_FULL_PRICE_SEEN] == true

    override fun saveFullPriceSeen(isSeen: Boolean) {
        storage[TAG_FULL_PRICE_SEEN] = isSeen
    }
}
