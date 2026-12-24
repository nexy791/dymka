package com.ribsky.account.utils.ext

import android.content.Context
import com.ribsky.common.utils.ext.AlertsExt.Companion.showAlert

class AlertExt {

    companion object {

        fun Context.showReportAlert(onReport: () -> Unit) = showAlert(
            title = "Поскаржитися?",
            message = "Ми перевіримо ім'я та фото цього користувача, а в тебе його буде заблоковано. Він не дізнається, що це твоя скарга",
            positiveButton = "Надіслати скаргу",
            positiveAction = onReport,
            negativeButton = "Скасувати",
            negativeAction = {},
        )

        fun Context.showBlockAlert(name: String, onBlock: () -> Unit) = showAlert(
            title = "Заблокувати?",
            message = "$name зникне з усіх твоїх рейтингів, а профіль буде приховано. " +
                "Розблокувати можна будь-коли в налаштуваннях",
            positiveButton = "Заблокувати",
            positiveAction = onBlock,
            negativeButton = "Скасувати",
            negativeAction = {},
        )
    }
}
