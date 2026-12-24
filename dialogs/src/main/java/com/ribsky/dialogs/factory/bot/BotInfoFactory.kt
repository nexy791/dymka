package com.ribsky.dialogs.factory.bot

import com.ribsky.common.alias.commonDrawable
import com.ribsky.dialogs.base.DialogFactory
import com.ribsky.dialogs.base.SimpleDialog
import com.ribsky.dialogs.base.SimpleDialog.Companion.icon
import com.ribsky.dialogs.base.SimpleDialog.Companion.negativeButton
import com.ribsky.dialogs.base.SimpleDialog.Companion.positiveButton

class BotInfoFactory(
    private val positiveButtonCallback: () -> Unit = {},
) : DialogFactory {

    override fun createDialog(): SimpleDialog = SimpleDialog.create {
        title = "Інформація ℹ️"
        descriptionSize = 11f
        description =
            "Відповіді та переклади в цьому сервісі створює OpenAI, тому твої повідомлення, а для розбору помилок і твої відповіді з тестів та уроків надсилаються до OpenAI. Не пиши тут особистих даних. Розробники не надають жодних гарантій щодо перекладів і відповідей, явних чи неявних, зокрема гарантій точності, надійності, товарної придатності, відповідності певній меті та непорушення прав третіх сторін. Цей сервіс створено для допомоги у вивченні української мови, але він не гарантує 100% правильних відповідей, і ти користуєшся ним на власну відповідальність."
        icon {
            icon = commonDrawable.ic_outline_info_24
        }
        positiveButton {
            text = "Підтримка"
            callback = positiveButtonCallback
        }
        negativeButton {
            text = "Закрити"
        }
    }
}
