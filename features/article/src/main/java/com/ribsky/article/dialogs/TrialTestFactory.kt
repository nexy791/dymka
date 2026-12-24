package com.ribsky.article.dialogs

import com.ribsky.common.alias.commonDrawable
import com.ribsky.dialogs.base.DialogFactory
import com.ribsky.dialogs.base.SimpleDialog
import com.ribsky.dialogs.base.SimpleDialog.Companion.icon
import com.ribsky.dialogs.base.negativeButton
import com.ribsky.dialogs.base.positiveButton
import com.ribsky.domain.usecase.test.TestProgressInteractor

/** Only one closed test can be tried for free, so the article does not choose it by itself. */
class TrialTestFactory(private val onConfirm: () -> Unit) : DialogFactory {

    override fun createDialog(): SimpleDialog = SimpleDialog.create {
        title = "Спробуй тест безкоштовно"
        description = "${TestProgressInteractor.TRIAL_SIZE} запитань без підписки. Так можна відкрити лише один тест на твій вибір. " +
            "Він закріпиться після першої відповіді"
        icon {
            icon = commonDrawable.ic_round_help_outline_24
        }
        positiveButton {
            text = "Спробувати"
            callback = onConfirm
        }
        negativeButton {
            text = "Іншим разом"
        }
    }
}
