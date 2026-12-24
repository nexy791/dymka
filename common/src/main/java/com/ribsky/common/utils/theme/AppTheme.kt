package com.ribsky.common.utils.theme

import android.app.UiModeManager
import android.content.Context
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit

enum class AppTheme(val title: String) {
    SYSTEM("Як у системі"),
    LIGHT("Світла"),
    DARK("Темна");

    companion object {

        // Its own file: the choice stays after a sign-out, which clears the main one
        private const val PREFS = "theme"
        private const val PREF_THEME = "theme"

        fun get(context: Context): AppTheme =
            getPrefs(context).getString(PREF_THEME, null)
                ?.let { name -> entries.firstOrNull { it.name == name } }
                ?: SYSTEM

        fun set(context: Context, theme: AppTheme) {
            getPrefs(context).edit { putString(PREF_THEME, theme.name) }
            apply(context)
        }

        /** Since Android 12 the system remembers the choice and draws the splash screen with it. */
        fun apply(context: Context) {
            val theme = get(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (context.getSystemService(Context.UI_MODE_SERVICE) as UiModeManager)
                    .setApplicationNightMode(
                        when (theme) {
                            SYSTEM -> UiModeManager.MODE_NIGHT_AUTO
                            LIGHT -> UiModeManager.MODE_NIGHT_NO
                            DARK -> UiModeManager.MODE_NIGHT_YES
                        }
                    )
            } else {
                AppCompatDelegate.setDefaultNightMode(
                    when (theme) {
                        SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                        LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                        DARK -> AppCompatDelegate.MODE_NIGHT_YES
                    }
                )
            }
        }

        private fun getPrefs(context: Context) =
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }
}
