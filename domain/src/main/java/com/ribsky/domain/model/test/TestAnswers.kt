package com.ribsky.domain.model.test

data class TestAnswers(
    val correct: Int = 0,
    val total: Int = 0,
) {

    /** Per cent of the right answers, null before the first one. */
    val share: Int? get() = if (total > 0) correct * 100 / total else null
}
