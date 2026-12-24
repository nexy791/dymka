package com.ribsky.domain.repository

/** What the user has read and saved, by the ids of the articles. */
interface ArticleMarksRepository {

    fun getRead(): Set<String>

    fun setRead(id: String)

    fun getSaved(): Set<String>

    fun setSaved(id: String, isSaved: Boolean)
}
