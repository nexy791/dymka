package com.ribsky.dialogs.factory.favorite

import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonDrawable
import com.ribsky.dialogs.base.DialogFactory
import com.ribsky.dialogs.base.SimpleDialog
import com.ribsky.dialogs.base.SimpleDialog.Companion.icon
import com.ribsky.dialogs.base.negativeButton
import com.ribsky.dialogs.base.positiveButton

/** The next word has no place among the saved ones. */
class SaveLimitFactory(
    private val onPremium: () -> Unit,
    private val onRemove: () -> Unit,
) : DialogFactory {

    override fun createDialog(): SimpleDialog = SimpleDialog.create {
        Analytics.logEvent(Analytics.Event.SAVE_LIMIT)
        title = "Для нового слова немає місця"
        description =
            "Безкоштовно можна зберегти 5 слів. Прибери те, яке вже знаєш, або отримай Преміум: з ним обране без обмежень"
        icon {
            icon = commonDrawable.ic_round_favorite_24
        }
        positiveButton {
            text = "Преміум"
            callback = onPremium
        }
        negativeButton {
            text = "Мої слова"
            callback = onRemove
        }
    }
}
