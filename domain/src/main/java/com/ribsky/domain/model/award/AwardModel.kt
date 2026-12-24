package com.ribsky.domain.model.award

data class AwardModel(
    val award: Award,
    val isEarned: Boolean,
    /** How much of the goal is reached, never more than the goal. Null for other users: only the earned ones are known. */
    val count: Int?,
) {
    /** The same as a part of the goal, from 0 to 1. */
    val share: Float get() = (count ?: 0).toFloat() / award.goal
}
