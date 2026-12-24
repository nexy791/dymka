package com.ribsky.dialogs.factory.success

import com.ribsky.dialogs.base.ButtonConfig

/**
 * The offer to explain the mistakes of a finished test or lesson.
 *
 * @param count how many of them the cat explains
 * @param allCount all of them, after a long test there may be more
 */
class ReviewAction(
    private val count: Int,
    private val allCount: Int,
    private val onReview: () -> Unit,
) {

    /** Above the list of the mistakes. */
    val title: String get() = if (count < allCount) "Варто повторити: останні $count" else "Варто повторити"

    fun toButton() = ButtonConfig(
        text = if (count < allCount) "Розібрати останні помилки ($count) \uD83D\uDE3A" else "Розібрати помилки ($count) \uD83D\uDE3A",
        callback = onReview
    )
}
