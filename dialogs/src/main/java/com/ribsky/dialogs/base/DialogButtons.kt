package com.ribsky.dialogs.base

import androidx.core.view.isVisible
import com.google.android.material.button.MaterialButton
import com.ribsky.common.utils.ext.TapExt.Companion.onTap

data class ButtonConfig(
    var text: String = "",
    var textColor: Int? = null,
    var backgroundColor: Int? = null,
    var isDismiss: Boolean = true,
    var isShow: Boolean = true,
    var icon: Int? = null,
    var callback: (() -> Unit)? = null,
)

interface ButtonsConfig {
    var positiveButton: ButtonConfig?
    var negativeButton: ButtonConfig?
}

fun ButtonsConfig.positiveButton(block: ButtonConfig.() -> Unit) {
    positiveButton = ButtonConfig().apply(block)
}

fun ButtonsConfig.negativeButton(block: ButtonConfig.() -> Unit) {
    negativeButton = ButtonConfig().apply(block)
}

internal fun MaterialButton.bind(button: ButtonConfig?, dismiss: () -> Unit) {
    isVisible = button?.isShow == true
    if (button == null) return
    text = button.text
    button.textColor?.let { setTextColor(it) }
    button.backgroundColor?.let { setBackgroundColor(it) }
    button.icon?.let { setCompoundDrawablesWithIntrinsicBounds(it, 0, 0, 0) }
    onTap {
        button.callback?.invoke()
        if (button.isDismiss) dismiss()
    }
}
