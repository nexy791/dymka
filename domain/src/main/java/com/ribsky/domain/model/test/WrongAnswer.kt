package com.ribsky.domain.model.test

/** A question of a test with the wrong answer of the user, without the HTML of the content. */
data class WrongAnswer(
    val task: String,
    val options: List<String>,
    val picked: String,
    val correct: String,
)
