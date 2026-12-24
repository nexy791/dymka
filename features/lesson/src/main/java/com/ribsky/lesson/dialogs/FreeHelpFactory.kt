package com.ribsky.lesson.dialogs

import com.ribsky.common.alias.commonDrawable
import com.ribsky.dialogs.base.DialogFactory
import com.ribsky.dialogs.base.SimpleDialog
import com.ribsky.dialogs.base.SimpleDialog.Companion.icon
import com.ribsky.dialogs.base.negativeButton
import com.ribsky.dialogs.base.positiveButton

/** Warns that the hint or the solution is the only free one, so that nobody spends it by accident. */
class FreeHelpFactory private constructor(
    private val title: String,
    private val description: String,
    private val confirm: String,
    private val cancel: String,
    private val onConfirm: () -> Unit,
) : DialogFactory {

    override fun createDialog(): SimpleDialog = SimpleDialog.create {
        title = this@FreeHelpFactory.title
        description = this@FreeHelpFactory.description
        icon {
            icon = commonDrawable.ic_round_help_outline_24
        }
        positiveButton {
            text = confirm
            callback = onConfirm
        }
        negativeButton {
            text = cancel
        }
    }

    companion object {
        fun createHint(onConfirm: () -> Unit) = FreeHelpFactory(
            title = "Одна безкоштовна підказка",
            description = "Без Преміуму підказка доступна один раз на всі уроки. Показати її зараз?",
            confirm = "Показати",
            cancel = "Іншим разом",
            onConfirm = onConfirm
        )

        fun createSolution(onConfirm: () -> Unit) = FreeHelpFactory(
            title = "Одна безкоштовна відповідь",
            description = "Без Преміуму готову відповідь можна подивитися один раз на всі уроки. Показати її зараз?",
            confirm = "Показати",
            cancel = "Спробую ще",
            onConfirm = onConfirm
        )
    }
}
