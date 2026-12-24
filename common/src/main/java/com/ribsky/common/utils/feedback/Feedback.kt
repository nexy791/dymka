package com.ribsky.common.utils.feedback

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.ribsky.core.storage.Storage

/** What the user can switch off in the settings. Both are on at first. */
enum class Feedback {
    SOUND, VIBRATION;

    private val key get() = booleanPreferencesKey(name)

    fun isOn(context: Context): Boolean = getStorage(context)[key] ?: true

    fun toggle(context: Context) {
        getStorage(context)[key] = !isOn(context)
    }

    private companion object {

        // Its own file: the choice stays after a sign-out, which clears the main one
        fun getStorage(context: Context) = Storage.of(context, "feedback")
    }
}
