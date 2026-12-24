package com.ribsky.settings.model

sealed class Settings {

    abstract val id: Int

    enum class Type {
        SHARE, SUPPORT, CONTACT, THEME, TEXT_SIZE, SOUND, VIBRATION, REMINDER, NEWS, RATE, LIBRARY,
        RULES, PRIVACY, BLOCKED, EXIT, DELETE
    }

    /**
     * @param isChecked the state of a switch, null for the usual row with an arrow
     * @param value the current choice, shown instead of the arrow
     */
    data class SettingsModel(
        override val id: Int,
        val title: String,
        val drawable: Int,
        val type: Type,
        val isChecked: Boolean? = null,
        val value: String? = null,
        val description: String? = null,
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
