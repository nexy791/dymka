package com.ribsky.domain.model.award

data class AwardModel(
    val award: Award,
    val isEarned: Boolean,
    /** How much of the goal is reached, never more than the goal. */
    val count: Int,
)
