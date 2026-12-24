package com.ribsky.tests.utils

import android.app.Activity
import com.google.android.play.core.review.ReviewManagerFactory
import com.ribsky.analytics.Analytics

/**
 * The window of the store above the screen. The store decides whether it appears and does not tell the app.
 *
 * @param onAsked not called without the store or the internet, so the next good result tries again
 */
fun Activity.askStoreReview(onAsked: () -> Unit) {
    val manager = ReviewManagerFactory.create(this)
    manager.requestReviewFlow().addOnSuccessListener { info ->
        if (isFinishing || isDestroyed) return@addOnSuccessListener
        Analytics.logEvent(Analytics.Event.STORE_REVIEW_ASK)
        manager.launchReviewFlow(this, info).addOnSuccessListener { onAsked() }
    }
}
