package com.ribsky.domain.model.streak

/** Days were missed, but the streak of [streak] days is still alive. */
data class StreakFreeze(
    val streak: Int,
    val missedDays: Int,
    val freezesLeft: Int,
)
