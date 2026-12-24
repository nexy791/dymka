package com.ribsky.settings.model

sealed class Settings {

    abstract val id: Int

    enum class Type {
        SHARE, SUPPORT, CONTACT, THEME, TEXT_SIZE, SOUND, VIBRATION, REMINDER, RATE, UPDATE, LIBRARY,
        RULES, PRIVACY, BLOCKED, EXIT, DELETE
    }

    /** @param isChecked the state of a switch, null for the usual row with an arrow */
    data class SettingsModel(
        override val id: Int,
        val title: String,
        val drawable: Int,
        val type: Type,
        val isChecked: Boolean? = null,
    ) : Settings()

    data class LabelModel(
        override val id: Int,
        val label: String,
    ) : Settings()

    data class VersionModel(
        override val id: Int,
        val version: String,
    ) : Settings()
}
