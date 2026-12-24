package com.ribsky.data.repository

import androidx.datastore.preferences.core.intPreferencesKey
import com.ribsky.core.storage.Storage
import com.ribsky.data.service.offline.time.TimeService
import com.ribsky.domain.repository.SettingsRepository

class SettingsRepositoryImpl(
    private val storage: Storage,
    private val timeService: TimeService,
) : SettingsRepository {

    override val isShouldShowRateDialog: Boolean
        get() = calculateRateDialog()

    override val lastTimeUpdate: Long
        get() = timeService.getLastTimeUpdate()

    private fun calculateRateDialog(): Boolean {
        val currentCount = storage[KEY_RATE_DIALOG] ?: 0
        if (currentCount == 4) return false
        return (currentCount == 3).also {
            storage[KEY_RATE_DIALOG] = currentCount + 1
        }
    }

    companion object {
        private val KEY_RATE_DIALOG = intPreferencesKey("KEY_RATE_DIALOG")
    }
}
