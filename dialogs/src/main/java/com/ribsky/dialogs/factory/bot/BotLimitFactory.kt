package com.ribsky.dialogs.factory.bot

import com.ribsky.common.alias.commonDrawable
import com.ribsky.dialogs.base.DialogFactory
import com.ribsky.dialogs.base.SimpleDialog
import com.ribsky.dialogs.base.SimpleDialog.Companion.icon
import com.ribsky.dialogs.base.SimpleDialog.Companion.negativeButton
import com.ribsky.dialogs.base.SimpleDialog.Companion.positiveButton

class BotLimitFactory(
    private val positiveButtonCallback: () -> Unit = {},
) : DialogFactory {

    override fun createDialog(): SimpleDialog = SimpleDialog.create {
        title = "Перевищення швидкості! \uD83D\uDC08"
        description =
            "З Преміумом я відповідаю до 500 разів на день, а безкоштовно — 20 разів у перший день і 5 разів у наступні"
        icon {
            icon = commonDrawable.ic_outline_offline_bolt_24
        }
        positiveButton {
            text = "Більше"
            callback = positiveButtonCallback
        }
        negativeButton {
            text = "Закрити"
        }
    }
}
