package com.ribsky.data.repository

import androidx.datastore.preferences.core.intPreferencesKey
import com.ribsky.core.storage.Storage
import com.ribsky.domain.repository.BlitzRepository

class BlitzRepositoryImpl(
    private val storage: Storage,
) : BlitzRepository {

    override fun getRecord(): Int = storage[PREF_RECORD] ?: 0

    override fun setRecord(record: Int) {
        storage[PREF_RECORD] = record
    }

    private companion object {
        val PREF_RECORD = intPreferencesKey("blitz_record")
    }
}
