package com.ribsky.billing.manager

import android.content.SharedPreferences
import androidx.core.content.edit
import com.ribsky.billing.wrapper.BillingClientWrapper
import java.util.concurrent.TimeUnit

class SubMangerImpl(
    private val sharedPreferences: SharedPreferences,
) : SubManager {

    companion object {
        private const val TAG = "SUB_KEY"
        private const val TAG_SKU = "SUB_KEY_SKU"
        private const val TAG_REVIEW_CODE = "SUB_KEY_REVIEW_CODE"
        private const val TAG_DISCOUNT = "SUB_KEY_DISCOUNT"
        private const val TAG_SUB_WAS_RESTORED = "SUB_KEY_SUB_WAS_RESTORED"
        private const val TAG_PAYWALL_TIME = "SUB_KEY_PAYWALL_TIME"
        private const val TAG_WELCOME_DISCOUNT_TIME = "SUB_KEY_WELCOME_DISCOUNT_TIME"
        private const val TAG_FULL_PRICE_SEEN = "SUB_KEY_FULL_PRICE_SEEN"
        private const val TAG_FIRST_PAYWALL = "SUB_KEY_FIRST_PAYWALL"
        private val PAYWALL_INTERVAL = TimeUnit.DAYS.toMillis(7)
        private const val REGISTER_DISCOUNT_HOURS = 36
        private const val WELCOME_DISCOUNT_HOURS = 24
        private val HOUR = TimeUnit.HOURS.toMillis(1)
    }

    // The store is asked at every start and knows nothing about the code, so the code is kept apart
    override fun isSub(): Boolean = sharedPreferences.getBoolean(TAG, false) || reviewCodeHash != null

    override fun saveSub(isSub: Boolean) {
        sharedPreferences.edit {
            putBoolean(TAG, isSub)
        }
        if (isSub) saveFullPriceSeen(false)
    }

    override var reviewCodeHash: String?
        get() = sharedPreferences.getString(TAG_REVIEW_CODE, null)
        set(value) {
            sharedPreferences.edit {
                putString(TAG_REVIEW_CODE, value)
            }
            if (value != null) saveFullPriceSeen(false)
        }

    override fun checkReviewCode(currentHash: String) {
        if (reviewCodeHash != null && reviewCodeHash != currentHash) reviewCodeHash = null
    }

    override fun getSku(): BillingClientWrapper.Product? =
        sharedPreferences.getString(TAG_SKU, "")?.let {
            BillingClientWrapper.Product.fromSku(it)
        }

    override fun updateSku(sku: BillingClientWrapper.Product?) {
        sharedPreferences.edit {
            putString(TAG_SKU, sku?.sku)
        }
    }

    override fun saveDiscountState(isDiscount: Boolean) {
        sharedPreferences.edit {
            putBoolean(TAG_DISCOUNT, isDiscount)
        }
    }

    override fun isDiscount(): Boolean {
        return sharedPreferences.getBoolean(TAG_DISCOUNT, false)
    }

    override fun isSubWasRestored(): Boolean =
        sharedPreferences.getBoolean(TAG_SUB_WAS_RESTORED, false)


    override fun saveSubWasRestored(isSubWasRestored: Boolean) {
        sharedPreferences.edit {
            putBoolean(TAG_SUB_WAS_RESTORED, isSubWasRestored)
        }
    }

    // A clock moved back must not hide the paywall for good
    override fun isPayWallAllowed(): Boolean {
        val passed = System.currentTimeMillis() - sharedPreferences.getLong(TAG_PAYWALL_TIME, 0)
        return passed !in 0 until PAYWALL_INTERVAL
    }

    override fun savePayWallShown() {
        sharedPreferences.edit {
            putLong(TAG_PAYWALL_TIME, System.currentTimeMillis())
        }
    }

    override var welcomeDiscountTime: Long
        get() = sharedPreferences.getLong(TAG_WELCOME_DISCOUNT_TIME, 0)
        set(value) = sharedPreferences.edit {
            putLong(TAG_WELCOME_DISCOUNT_TIME, value)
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
        if (sharedPreferences.getBoolean(TAG_FIRST_PAYWALL, false)) return false
        sharedPreferences.edit {
            putBoolean(TAG_FIRST_PAYWALL, true)
        }
        return true
    }

    override fun isFullPriceSeen(): Boolean =
        welcomeDiscountTime == 0L && sharedPreferences.getBoolean(TAG_FULL_PRICE_SEEN, false)

    override fun saveFullPriceSeen(isSeen: Boolean) {
        sharedPreferences.edit {
            putBoolean(TAG_FULL_PRICE_SEEN, isSeen)
        }
    }
}
