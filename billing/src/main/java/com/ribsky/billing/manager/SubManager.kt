package com.ribsky.billing.manager

import com.ribsky.billing.wrapper.BillingClientWrapper
import kotlinx.coroutines.flow.Flow

interface SubManager {

    fun isSub(): Boolean

    // Premium from the store, now and after every change
    fun observeSub(): Flow<Boolean>

    fun saveSub(isSub: Boolean)

    // SHA-256 of the code for the reviewers of the store that has opened Premium, null without it
    var reviewCodeHash: String?

    // A code changed or deleted in the console no longer gives Premium
    fun checkReviewCode(currentHash: String)

    fun getSku(): BillingClientWrapper.Product?

    fun updateSku(sku: BillingClientWrapper.Product?)

    fun saveDiscountState(isDiscount: Boolean)

    fun isDiscount(): Boolean

    fun isSubWasRestored(): Boolean

    fun saveSubWasRestored(isSubWasRestored: Boolean)

    // Without a discount the paywall is shown at most once a week
    fun isPayWallAllowed(): Boolean

    fun savePayWallShown()

    // When the 24-hour discount has started, 0 if it is unused
    var welcomeDiscountTime: Long

    // The end of the 36 hours after the registration or of the 24-hour discount, null if both are over
    fun getWelcomeDiscountEnd(registerTime: Long): Long?

    // The 24-hour discount is given once
    fun startWelcomeDiscount()

    // True only for the first call
    fun takeFirstPayWall(): Boolean

    // The full price was shown, nothing was bought and the 24-hour discount is unused
    fun isFullPriceSeen(): Boolean

    fun saveFullPriceSeen(isSeen: Boolean)
}
