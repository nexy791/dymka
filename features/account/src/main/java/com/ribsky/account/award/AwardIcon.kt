package com.ribsky.account.award

import android.content.res.ColorStateList
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.ribsky.common.R

private const val CLOSED_ALPHA = 0.4f

/** The sign of an award in its circle, a closed one is grey and pale. */
internal fun TextView.showAward(look: AwardLook, isEarned: Boolean) {
    text = look.icon
    val color = if (isEarned) R.color.award else R.color.field
    backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, color))
    alpha = if (isEarned) 1f else CLOSED_ALPHA
}
