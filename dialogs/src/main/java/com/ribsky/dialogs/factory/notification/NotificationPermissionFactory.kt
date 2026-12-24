package com.ribsky.dialogs.factory.notification

import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonDrawable
import com.ribsky.dialogs.base.DialogFactory
import com.ribsky.dialogs.base.SimpleDialog
import com.ribsky.dialogs.base.SimpleDialog.Companion.icon
import com.ribsky.dialogs.base.negativeButton
import com.ribsky.dialogs.base.positiveButton

class NotificationPermissionFactory(
    private val onDismiss: (isConfirmed: Boolean) -> Unit,
) : DialogFactory {

    private var isConfirmed = false

    override fun createDialog(): SimpleDialog = SimpleDialog.create {
        Analytics.logEvent(Analytics.Event.NOTIFICATION_DIALOG_OPEN)
        title = "Увімкнути сповіщення?\u00A0\uD83D\uDD14"
        // The permission also lets the news in, they are on from the start
        description = "Нагадаємо про серію, якщо урок ще не пройдено, й інколи підкажемо цікавий урок, " +
            "тест або добірку. Усе можна змінити в налаштуваннях"
        icon {
            icon = commonDrawable.ic_outline_notification_add_24
        }
        positiveButton {
            text = "Увімкнути"
            callback = {
                Analytics.logEvent(Analytics.Event.NOTIFICATION_DIALOG_CLICK)
                isConfirmed = true
            }
        }
        negativeButton {
            text = "Ні, дякую"
        }
        onDismiss = { this@NotificationPermissionFactory.onDismiss(isConfirmed) }
    }
}
