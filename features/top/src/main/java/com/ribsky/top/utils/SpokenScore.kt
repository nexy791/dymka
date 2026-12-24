package com.ribsky.top.utils

import com.ribsky.common.utils.ext.ViewExt.Companion.formatAnswers
import com.ribsky.common.utils.ext.ViewExt.Companion.formatDays
import com.ribsky.common.utils.ext.ViewExt.Companion.formatPoints
import com.ribsky.common.utils.ext.ViewExt.Companion.formatStarsCount
import com.ribsky.common.R.drawable as commonDrawable

/** The screen tells what the number means only with an icon. */
fun getSpokenScore(score: Int, icon: Int): String = when (icon) {
    commonDrawable.ic_round_local_fire_department_24 -> "${score.formatDays()} поспіль"
    commonDrawable.ic_round_star_border_24 -> score.formatStarsCount()
    commonDrawable.ic_outline_history_edu_24 -> "Пройдено уроків: $score"
    commonDrawable.ic_outline_timer_24 -> "Рекорд бліцу: ${score.formatAnswers()}"
    else -> score.formatPoints()
}

fun getMedal(place: Int): String? = when (place) {
    1 -> "🥇"
    2 -> "🥈"
    3 -> "🥉"
    else -> null
}
