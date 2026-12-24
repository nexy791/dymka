package com.ribsky.dialogs.factory.error

import androidx.fragment.app.Fragment
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.utils.ext.ActionExt.Companion.openWifiSettings
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.dialogs.base.DialogFactory
import com.ribsky.dialogs.base.SimpleDialog
import com.ribsky.dialogs.base.SimpleDialog.Companion.icon
import com.ribsky.dialogs.base.negativeButton
import com.ribsky.dialogs.base.positiveButton

class ConnectionErrorFactory(
    private val positiveButtonCallback: () -> Unit = {},
    private val negativeButtonCallback: () -> Unit = {},
) : DialogFactory {

    override fun createDialog(): SimpleDialog = SimpleDialog.create {
        title = "Біп-буп! \uD83D\uDCF6"
        description = "Перевір підключення до інтернету та спробуй ще раз"
        icon {
            icon = commonDrawable.ic_round_wifi_off_24
        }
        positiveButton {
            text = "Налаштування"
            callback = positiveButtonCallback
        }
        negativeButton {
            text = "Закрити"
            callback = negativeButtonCallback
        }
    }

    companion object {
        /** The same with «Спробувати ще раз». */
        fun Fragment.showConnectionError(onRetry: () -> Unit) =
            showBottomSheetDialog(ConnectionRetrySheet({ openWifiSettings() }, onRetry))

        fun Fragment.showConnectionError() =
            showBottomSheetDialog(ConnectionErrorFactory({ openWifiSettings() }).createDialog())
    }
}
