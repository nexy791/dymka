package com.ribsky.test.model

import com.ribsky.domain.model.stress.StressWordModel

/** The screen with the list. */
class StressWords(
    val items: List<StressWordItem>,
    val learnedCount: Int,
    val totalCount: Int,
)

data class StressWordItem(
    val word: StressWordModel,
    val isLearned: Boolean,
)
