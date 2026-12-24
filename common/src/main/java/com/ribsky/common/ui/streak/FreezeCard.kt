package com.ribsky.common.ui.streak

import com.ribsky.common.databinding.ViewFreezeCardBinding
import com.ribsky.common.utils.ext.ViewExt.Companion.formatDays

// The two words stay on one line
private const val PER_WEEK = "за\u00A0тиждень"

/** @param premium how many freezes there are with Premium */
fun ViewFreezeCardBinding.show(left: Int, limit: Int, premium: Int) {
    freezes.show(left, limit, premium)
    tvLeft.text = when {
        left <= 0 -> "Цього тижня вже використано"
        left < limit -> "Цього тижня можна пропустити ще ${left.formatDays()}"
        else -> "Можна пропустити ${left.formatDays()} $PER_WEEK"
    }
}

fun Int.formatFreezeOffer(): String = "⭐️ З Преміумом можна пропустити ${formatDays()} $PER_WEEK"
