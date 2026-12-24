package com.ribsky.dialogs.factory.bot

import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.utils.ext.ViewExt.Companion.formatAnswers
import com.ribsky.dialogs.base.DialogFactory
import com.ribsky.dialogs.base.SimpleDialog
import com.ribsky.dialogs.base.SimpleDialog.Companion.icon
import com.ribsky.dialogs.base.negativeButton
import com.ribsky.dialogs.base.positiveButton

/**
 * How many answers are left, or that they are over and what to do until tomorrow.
 *
 * @param daily all the answers of a day, the used ones too
 * @param onLesson null in the middle of a test: the sheet does not lead away from it
 */
class BotLimitFactory(
    private val daily: Int,
    private val left: Int,
    private val isPremium: Boolean,
    private val onLesson: (() -> Unit)? = null,
    private val onPremium: () -> Unit = {},
) : DialogFactory {

    override fun createDialog(): SimpleDialog = SimpleDialog.create {
        icon {
            icon = commonDrawable.ic_outline_offline_bolt_24
        }
        title = if (left > 0) {
            "На сьогодні ще ${left.formatAnswers()}\u00A0\uD83D\uDC08"
        } else {
            "На сьогодні ${daily.formatAnswers()} використано\u00A0\uD83D\uDC08"
        }
        description = when {
            left > 0 && isPremium -> "З Преміумом я відповідаю до $PREMIUM_ANSWERS разів на день, тож питай скільки треба"
            left > 0 -> "Нові відповіді з’являються щодня. $PREMIUM"
            else -> listOfNotNull(
                "Завтра буде ще $daily",
                "А поки пройди урок або тест".takeIf { onLesson != null },
                PREMIUM.takeUnless { isPremium }
            ).joinToString(". ")
        }
        if (left == 0 && onLesson != null) {
            negativeButton {
                text = "Пройти урок"
                callback = onLesson
            }
        } else if (!isPremium) {
            negativeButton { text = "Зрозуміло" }
        }
        positiveButton {
            text = if (isPremium) "Зрозуміло" else "Преміум"
            callback = onPremium.takeUnless { isPremium }
        }
    }

    private companion object {
        const val PREMIUM_ANSWERS = 500
        const val PREMIUM = "З Преміумом — до $PREMIUM_ANSWERS на день, і я поясню кожну помилку в тестах"
    }
}
