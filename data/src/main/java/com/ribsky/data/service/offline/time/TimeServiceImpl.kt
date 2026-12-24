package com.ribsky.data.service.offline.time

import androidx.datastore.preferences.core.longPreferencesKey
import com.ribsky.core.storage.Storage
import java.util.Date

class TimeServiceImpl(
    private val storage: Storage,
) : TimeService {

    // 4 hours
    override fun isNeedUpdate(): Boolean {
        val lastTimeUpdate = getLastTimeUpdate()
        if (lastTimeUpdate <= 0L) return true
        val currentTime = Date().time
        return currentTime - lastTimeUpdate > 14400000 || currentTime < lastTimeUpdate
    }

    override fun saveLastTimeUpdate() {
        storage[KEY_LAST_UPDATE] = Date().time
    }

    override fun getLastTimeUpdate(): Long = storage[KEY_LAST_UPDATE] ?: 0

    private companion object {
        private const val KEY_VERSION = "1.0.1"
        private val KEY_LAST_UPDATE = longPreferencesKey("last_update_$KEY_VERSION")
    }
}
