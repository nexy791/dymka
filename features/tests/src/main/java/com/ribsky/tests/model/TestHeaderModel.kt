package com.ribsky.tests.model

data class TestHeaderModel(
    val score: Int,
    val blitzRecord: Int,
    /** Null while the words are not loaded. */
    val stress: StressProgress?,
    val savedWordsCount: Int,
    val savedStressCount: Int,
)

data class StressProgress(val learned: Int, val total: Int)
