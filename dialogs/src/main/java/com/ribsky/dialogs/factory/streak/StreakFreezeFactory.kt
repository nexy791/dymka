package com.ribsky.dialogs.factory.streak

import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.utils.ext.ViewExt.Companion.formatDays
import com.ribsky.dialogs.base.DialogFactory
import com.ribsky.dialogs.base.SimpleDialog
import com.ribsky.dialogs.base.SimpleDialog.Companion.icon
import com.ribsky.dialogs.base.SimpleDialog.Companion.negativeButton
import com.ribsky.dialogs.base.SimpleDialog.Companion.positiveButton

/** Explains why the streak is alive after a missed day. */
class StreakFreezeFactory(
    private val streak: Int,
    private val missedDays: Int,
    private val freezesLeft: Int,
    /** Null for the users who have Premium. */
    private val premiumFreezes: Int?,
    private val onPremium: () -> Unit,
    private val onCalendar: () -> Unit,
) : DialogFactory {

    override fun createDialog(): SimpleDialog = SimpleDialog.create {
        title = "Серію врятовано ❄️"
        description = "${getReason()}\n\n${getAdvice()}"
        imageColor = FROZEN_COLOR
        icon {
            icon = commonDrawable.ic_round_ac_unit_24
        }
        positiveButton {
            text = "Зрозуміло"
        }
        negativeButton {
            text = if (premiumFreezes != null) "Преміум" else "Календар"
            callback = if (premiumFreezes != null) onPremium else onCalendar
        }
    }

    private fun getReason(): String {
        val days = if (missedDays > 1) "Останні ${missedDays.formatDays()}" else "Вчора"
        return "$days занять не було, тому спрацювала заморозка. Серія на місці: ${streak.formatDays()} поспіль."
    }

    private fun getAdvice(): String {
        val left =
            if (freezesLeft > 0) "Цього тижня можна пропустити ще ${freezesLeft.formatDays()}."
            else "Заморозки на цей тиждень скінчилися: виконай завдання сьогодні, щоб серія не згоріла."
        val offer = premiumFreezes?.let { " З Преміумом можна пропускати ${it.formatDays()} на тиждень." }
        return left + offer.orEmpty()
    }

    private companion object {
        const val FROZEN_COLOR = 0xFF4A9BD9.toInt()
    }
}
