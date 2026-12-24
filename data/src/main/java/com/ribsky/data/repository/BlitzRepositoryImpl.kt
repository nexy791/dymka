package com.ribsky.data.repository

import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.ribsky.core.storage.Storage
import com.ribsky.domain.model.blitz.BlitzSettings
import com.ribsky.domain.repository.BlitzRepository

class BlitzRepositoryImpl(
    private val storage: Storage,
) : BlitzRepository {

    override fun getRecord(): Int = storage[PREF_RECORD] ?: 0

    override fun setRecord(record: Int) {
        storage[PREF_RECORD] = record
    }

    override fun getSettings() = BlitzSettings(
        time = storage[PREF_TIME] ?: BlitzSettings.RECORD_TIME,
        goal = storage[PREF_GOAL],
        tests = storage[PREF_TESTS]
    )

    override fun setSettings(settings: BlitzSettings) = storage.edit {
        it[PREF_TIME] = settings.time
        settings.goal?.let { goal -> it[PREF_GOAL] = goal } ?: it.remove(PREF_GOAL)
        settings.tests?.let { tests -> it[PREF_TESTS] = tests } ?: it.remove(PREF_TESTS)
    }

    private companion object {
        val PREF_RECORD = intPreferencesKey("blitz_record")
        val PREF_TIME = intPreferencesKey("blitz_time")
        val PREF_GOAL = intPreferencesKey("blitz_goal")
        val PREF_TESTS = stringSetPreferencesKey("blitz_tests")
    }
}
