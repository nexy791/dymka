package com.ribsky.domain.model.streak

/** The days are counted back from today: 0 is today, 1 is yesterday. */
data class StreakHistory(
    val done: Set<Int> = emptySet(),
    val frozen: Set<Int> = emptySet(),
)
