package com.ribsky.domain.repository

/** The window of the store for a review: once on this phone, whoever is signed in. */
interface StoreReviewRepository {

    fun isAsked(): Boolean

    fun setAsked()
}
