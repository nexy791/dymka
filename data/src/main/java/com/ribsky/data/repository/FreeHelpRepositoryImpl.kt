package com.ribsky.data.repository

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.ribsky.core.storage.Storage
import com.ribsky.domain.repository.FreeHelpRepository

/**
 * @param phoneStorage is not cleared with the data of the user. Every guest has a new account,
 * so neither a sign-out nor the deletion of the account may bring one more hint
 */
class FreeHelpRepositoryImpl(
    private val phoneStorage: Storage,
) : FreeHelpRepository {

    override var hintTask: String?
        get() = phoneStorage[PREF_HINT]
        set(value) {
            phoneStorage[PREF_HINT] = value
        }

    override var isSolutionUsed: Boolean
        get() = phoneStorage[PREF_SOLUTION] ?: false
        set(value) {
            phoneStorage[PREF_SOLUTION] = value
        }

    private companion object {
        val PREF_HINT = stringPreferencesKey("free_hint")
        val PREF_SOLUTION = booleanPreferencesKey("free_solution")
    }
}
