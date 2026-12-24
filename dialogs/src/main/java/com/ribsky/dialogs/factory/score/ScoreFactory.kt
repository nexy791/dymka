package com.ribsky.dialogs.factory.score

import com.ribsky.common.alias.commonDrawable
import com.ribsky.dialogs.base.DialogFactory
import com.ribsky.dialogs.base.SimpleDialog
import com.ribsky.dialogs.base.SimpleDialog.Companion.icon
import com.ribsky.dialogs.base.SimpleDialog.Companion.negativeButton
import com.ribsky.dialogs.base.SimpleDialog.Companion.positiveButton

/** The button is not shown without [onPremium]. */
class ScoreFactory(
    private val onPremium: (() -> Unit)?,
) : DialogFactory {

    override fun createDialog(): SimpleDialog = SimpleDialog.create {
        title = "Балів за тести"
        description = "Проходь тести та отримуй бали, щоб підніматись у рейтингу"
        icon {
            icon = commonDrawable.ic_outline_collections_bookmark_24
        }
        positiveButton {
            text = "Добре"
        }
        negativeButton {
            text = "Преміум"
            isShow = onPremium != null
            callback = onPremium
        }
    }

}
