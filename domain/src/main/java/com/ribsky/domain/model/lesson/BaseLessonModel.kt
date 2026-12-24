package com.ribsky.domain.model.lesson

interface BaseLessonModel {
    val id: String
    val sort: Int
    val paragraphId: String
    val name: String
    val description: String
    val content: String
    val hasPrem: Boolean
    var isDone: Boolean
    var stars: Int

    /** How long the lesson is. Null when the server does not know it yet. */
    val tasks: Int? get() = null
    val minutes: Int? get() = null

    /** The Преміум lesson that the user has chosen to open for free. */
    var isGift: Boolean

    fun isInProgress(): Boolean = content.isEmpty()

    fun isOpenFor(isSub: Boolean): Boolean = isSub || !hasPrem || isGift
}
