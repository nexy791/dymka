package com.ribsky.dialogs.factory.success

/**
 * A wrong answer in the list after a test.
 *
 * @param isSaved asked again when the sheet comes back to the front
 * @param onLike null when the word cannot be saved
 */
class ResultMistake(
    val question: String,
    val answer: String,
    val isSaved: () -> Boolean = { false },
    val onLike: (() -> Unit)? = null,
)
