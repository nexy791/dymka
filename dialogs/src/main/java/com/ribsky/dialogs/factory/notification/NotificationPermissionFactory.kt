package com.ribsky.dialogs.factory.notification

import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonDrawable
import com.ribsky.dialogs.base.DialogFactory
import com.ribsky.dialogs.base.SimpleDialog
import com.ribsky.dialogs.base.SimpleDialog.Companion.icon
import com.ribsky.dialogs.base.SimpleDialog.Companion.negativeButton
import com.ribsky.dialogs.base.SimpleDialog.Companion.positiveButton

class NotificationPermissionFactory(
    private val onDismiss: (isConfirmed: Boolean) -> Unit,
) : DialogFactory {

    private var isConfirmed = false

    override fun createDialog(): SimpleDialog = SimpleDialog.create {
        Analytics.logEvent(Analytics.Event.NOTIFICATION_DIALOG_OPEN)
        title = "Нагадати про серію? \uD83D\uDD25"
        description = "Одне нагадування на день і лише тоді, коли урок або тест ще не пройдено"
        icon {
            icon = commonDrawable.ic_outline_notification_add_24
        }
        positiveButton {
            text = "Нагадувати"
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
