package com.ribsky.settings.utils

import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.utils.theme.AppTheme
import com.ribsky.domain.model.text.TextSize
import com.ribsky.settings.model.Settings
import com.ribsky.settings.ui.text.title

object Settings {

    fun getList(
        theme: AppTheme,
        textSize: TextSize,
        isSoundOn: Boolean,
        isVibrationOn: Boolean,
        reminder: String,
        isNewsOn: Boolean,
        version: String,
    ) = listOf(
        Settings.LabelModel(0, "Застосунок"),
        Settings.SettingsModel(
            10,
            "Тема",
            commonDrawable.ic_outline_dark_mode_24,
            Settings.Type.THEME,
            value = theme.title
        ),
        Settings.SettingsModel(
            19,
            "Розмір тексту",
            commonDrawable.ic_round_format_size_24,
            Settings.Type.TEXT_SIZE,
            value = textSize.title
        ),
        Settings.SettingsModel(
            12,
            "Звуки",
            commonDrawable.ic_outline_volume_up_24,
            Settings.Type.SOUND,
            isChecked = isSoundOn
        ),
        Settings.SettingsModel(
            13,
            "Вібрація",
            commonDrawable.ic_outline_vibration_24,
            Settings.Type.VIBRATION,
            isChecked = isVibrationOn
        ),
        Settings.SettingsModel(
            11,
            "Нагадування",
            commonDrawable.ic_outline_notification_add_24,
            Settings.Type.REMINDER,
            value = reminder
        ),
        Settings.SettingsModel(
            20,
            "Новини",
            commonDrawable.ic_outline_campaign_24,
            Settings.Type.NEWS,
            isChecked = isNewsOn,
            description = "Нові історії, уроки й тести раз на тиждень"
        ),
        Settings.LabelModel(9, "Підтримка"),
        Settings.SettingsModel(
            1,
            "Розповісти про dymka",
            commonDrawable.ic_outline_share_24,
            Settings.Type.SHARE
        ),
        Settings.SettingsModel(
            4,
            "Оцінити",
            commonDrawable.ic_outline_star_rate_24,
            Settings.Type.RATE
        ),
        Settings.SettingsModel(
            3,
            "Написати нам",
            commonDrawable.ic_outline_email_24,
            Settings.Type.CONTACT
        ),
        Settings.SettingsModel(
            2,
            "Підтримати",
            commonDrawable.ic_outline_payments_24,
            Settings.Type.SUPPORT
        ),
        Settings.LabelModel(14, "Правила та приватність"),
        Settings.SettingsModel(
            15,
            "Правила",
            commonDrawable.ic_rounded_article_24,
            Settings.Type.RULES
        ),
        Settings.SettingsModel(
            16,
            "Конфіденційність",
            commonDrawable.ic_outline_lock_24,
            Settings.Type.PRIVACY
        ),
        Settings.SettingsModel(
            17,
            "Заблоковані користувачі",
            commonDrawable.ic_outline_block_24,
            Settings.Type.BLOCKED
        ),
        Settings.SettingsModel(
            6,
            "Ліцензії",
            commonDrawable.ic_outline_local_library_24,
            Settings.Type.LIBRARY
        ),
        Settings.LabelModel(5, "Акаунт"),
        Settings.SettingsModel(
            7,
            "Вийти з акаунта",
            commonDrawable.ic_round_exit_to_app_24,
            Settings.Type.EXIT
        ),
        Settings.SettingsModel(
            8,
            "Видалити акаунт",
            commonDrawable.ic_outline_delete_24,
            Settings.Type.DELETE
        ),
        Settings.VersionModel(18, version),
    )
}
