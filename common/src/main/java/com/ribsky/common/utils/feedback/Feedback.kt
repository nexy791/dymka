package com.ribsky.common.utils.feedback

import android.content.Context
import androidx.core.content.edit

/** What the user can switch off in the settings. Both are on at first. */
enum class Feedback {
    SOUND, VIBRATION;

    fun isOn(context: Context): Boolean = getPrefs(context).getBoolean(name, true)

    fun toggle(context: Context) {
        val isOn = isOn(context)
        getPrefs(context).edit { putBoolean(name, !isOn) }
    }

    private companion object {

        // Its own file: the choice stays after a sign-out, which clears the main one
        const val PREFS = "feedback"

        fun getPrefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }
}
