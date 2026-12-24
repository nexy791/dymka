package com.ribsky.analytics

import android.content.Context
import androidx.core.content.edit
import com.google.firebase.Firebase
import com.google.firebase.analytics.analytics
import com.google.firebase.crashlytics.crashlytics

/** What the app may send. The manifest keeps both off until the user allows them. */
enum class Consent {
    STATISTICS, CRASHES;

    fun isAllowed(context: Context): Boolean = getPrefs(context).getBoolean(name, false)

    // Firebase remembers the choice between launches
    fun set(context: Context, isAllowed: Boolean) {
        getPrefs(context).edit { putBoolean(name, isAllowed) }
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

        // Its own file: the choice stays after a sign-out, which clears the main one
        private const val PREFS = "consent"

        fun isAsked(context: Context): Boolean = entries.all { getPrefs(context).contains(it.name) }

        private fun getPrefs(context: Context) =
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }
}
