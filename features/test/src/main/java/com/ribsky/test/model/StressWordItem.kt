package com.ribsky.test.model

import com.ribsky.domain.model.stress.StressWordModel

data class StressWordItem(
    val word: StressWordModel,
    val isLearned: Boolean,
)
