package com.ribsky.data.repository

import androidx.datastore.preferences.core.booleanPreferencesKey
import com.ribsky.core.storage.Storage
import com.ribsky.domain.repository.StoreReviewRepository

/** @param phoneStorage is not cleared with the data of the user */
class StoreReviewRepositoryImpl(
    private val phoneStorage: Storage,
) : StoreReviewRepository {

    override fun isAsked(): Boolean = phoneStorage[PREF_ASKED] ?: false

    override fun setAsked() {
        phoneStorage[PREF_ASKED] = true
    }

    private companion object {
        val PREF_ASKED = booleanPreferencesKey("store_review_asked")
    }
}
