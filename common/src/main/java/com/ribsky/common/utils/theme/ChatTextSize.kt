package com.ribsky.common.utils.theme

import android.app.Activity
import android.content.Context
import com.ribsky.common.R
import com.ribsky.domain.model.text.TextSize

object ChatTextSize {

    /** Has to come before the layout of the screen. */
    fun Activity.applyTextSize(size: TextSize) {
        val overlay = when (size) {
            TextSize.SMALL -> R.style.ThemeOverlay_App_TextSmall
            TextSize.NORMAL -> return
            TextSize.LARGE -> R.style.ThemeOverlay_App_TextLarge
            TextSize.HUGE -> R.style.ThemeOverlay_App_TextHuge
        }
        theme.applyStyle(overlay, true)
    }

    /** In pixels, for the views that are created in the code. */
    fun Context.getChatTextSize(): Float {
        val attributes = obtainStyledAttributes(intArrayOf(R.attr.chatTextSize))
        return attributes.getDimension(0, 0f).also { attributes.recycle() }
    }
}
