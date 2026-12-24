package com.ribsky.common.ui.snackbar

import android.view.View
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.google.android.material.snackbar.Snackbar
import com.ribsky.common.R
import com.ribsky.common.utils.ext.TapExt.Companion.tapFeedback

/** A calm line at the bottom with one button. It goes away by itself. */
object ActionSnackbar {

    // Long enough to read the line and to reach the button
    private const val DURATION = 7_000
    private const val MAX_LINES = 4

    fun create(view: View, message: String, action: String, onAction: () -> Unit): Snackbar {
        val context = view.context
        return Snackbar.make(view, message, DURATION).apply {
            setBackgroundTint(ContextCompat.getColor(context, R.color.snackbar_background))
            setTextColor(ContextCompat.getColor(context, R.color.white))
            setActionTextColor(ContextCompat.getColor(context, R.color.snackbar_action))
            setAction(action) {
                it.tapFeedback()
                onAction()
            }
            setTextMaxLines(MAX_LINES)
            setFont(com.google.android.material.R.id.snackbar_text, R.font.e_ukraine_regular)
            setFont(com.google.android.material.R.id.snackbar_action, R.font.e_ukraine_medium)
        }
    }

    private fun Snackbar.setFont(id: Int, font: Int) {
        view.findViewById<TextView>(id)?.typeface = ResourcesCompat.getFont(context, font)
    }
}
