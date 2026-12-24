package com.ribsky.data.repository.test

import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.ribsky.core.storage.Storage
import com.ribsky.domain.repository.TestTrialRepository

/**
 * @param phoneStorage is not cleared with the data of the user. Every guest has a new account,
 * so neither a sign-out nor the deletion of the account may bring a second test
 */
class TestTrialRepositoryImpl(
    private val phoneStorage: Storage,
) : TestTrialRepository {

    override fun getTest(): String? = phoneStorage[PREF_TEST]

    override fun getUsedCount(): Int = phoneStorage[PREF_ANSWERS] ?: 0

    override fun setTest(id: String, usedCount: Int) = phoneStorage.edit {
        it[PREF_TEST] = id
        it[PREF_ANSWERS] = usedCount
    }

    private companion object {
        val PREF_TEST = stringPreferencesKey("free_test")
        val PREF_ANSWERS = intPreferencesKey("free_test_answers")
    }
}
