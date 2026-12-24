package com.ribsky.analytics

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.google.firebase.Firebase
import com.google.firebase.analytics.analytics
import com.google.firebase.crashlytics.crashlytics
import com.ribsky.core.storage.Storage

/** What the app may send. The manifest keeps both off until the user allows them. */
enum class Consent {
    STATISTICS, CRASHES;

    private val key get() = booleanPreferencesKey(name)

    fun isAllowed(context: Context): Boolean = getStorage(context)[key] ?: false

    // Firebase remembers the choice between launches
    fun set(context: Context, isAllowed: Boolean) {
        getStorage(context)[key] = isAllowed
        when (this) {
            STATISTICS -> setStatistics(isAllowed)
            CRASHES -> setCrashes(isAllowed)
        }
    }

    private fun setStatistics(isAllowed: Boolean) = with(Firebase.analytics) {
        setAnalyticsCollectionEnabled(isAllowed)
        if (!isAllowed) resetAnalyticsData()
    }

    // The reports written without a permission must not go out after it is given
    private fun setCrashes(isAllowed: Boolean) = with(Firebase.crashlytics) {
        setCrashlyticsCollectionEnabled(false)
        deleteUnsentReports()
        setCrashlyticsCollectionEnabled(isAllowed)
    }

    companion object {

        fun isAsked(context: Context): Boolean = entries.all { getStorage(context)[it.key] != null }

        // Its own file: the choice stays after a sign-out, which clears the main one
        private fun getStorage(context: Context) = Storage.of(context, "consent")
    }
}
