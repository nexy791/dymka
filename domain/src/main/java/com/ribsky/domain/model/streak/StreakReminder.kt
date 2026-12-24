package com.ribsky.domain.model.streak

sealed interface StreakReminder {

    /** A day can still be missed without losing the streak. */
    data class Waiting(val streak: Int) : StreakReminder

    /** The streak ends at midnight. */
    data class LastDay(val streak: Int) : StreakReminder

    data object Lost : StreakReminder
}
