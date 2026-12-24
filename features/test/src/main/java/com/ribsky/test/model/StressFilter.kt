package com.ribsky.test.model

/** @param isLearned null for all the words */
enum class StressFilter(val isLearned: Boolean?) {
    ALL(null), UNLEARNED(false), LEARNED(true)
}
