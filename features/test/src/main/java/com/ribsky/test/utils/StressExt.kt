package com.ribsky.test.utils

import android.text.Spanned
import android.text.style.ForegroundColorSpan
import androidx.core.text.buildSpannedString
import com.ribsky.common.utils.ext.ResourceExt.Companion.toColor

private const val STRESS_COLOR = "#FF7043"

/** Shows the stress as the exam does: with a capital letter. */
fun String.withStress(position: Int): CharSequence = buildSpannedString {
    append(this@withStress)
    replace(position, position + 1, this@withStress[position].uppercase())
    setSpan(
        ForegroundColorSpan(STRESS_COLOR.toColor()),
        position,
        position + 1,
        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
    )
}
