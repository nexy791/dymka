package com.ribsky.domain.model.article

interface BaseArticleModel {
    val id: String
    val sort: Int
    val categories: List<String>
    val name: String
    val image: String
    val description: String
    val content: String
    val hasPrem: Boolean

    /** The test on the same subject, null when there is none. */
    val testId: String? get() = null

    /** The topic of the lessons, the article is its cheat sheet. */
    val paragraphId: String? get() = null

    fun isInProgress(): Boolean = content.isEmpty()
}
