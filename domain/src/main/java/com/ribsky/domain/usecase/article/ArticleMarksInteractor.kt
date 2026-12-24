package com.ribsky.domain.usecase.article

import com.ribsky.domain.repository.ArticleMarksRepository

interface ArticleMarksInteractor {

    fun getRead(): Set<String>

    fun setRead(id: String)

    fun getSaved(): Set<String>

    /** Returns true when the article is saved now. */
    fun toggleSaved(id: String): Boolean
}

class ArticleMarksInteractorImpl(
    private val articleMarksRepository: ArticleMarksRepository,
) : ArticleMarksInteractor {

    override fun getRead() = articleMarksRepository.getRead()

    override fun setRead(id: String) = articleMarksRepository.setRead(id)

    override fun getSaved() = articleMarksRepository.getSaved()

    override fun toggleSaved(id: String): Boolean {
        val isSaved = id !in articleMarksRepository.getSaved()
        articleMarksRepository.setSaved(id, isSaved)
        return isSaved
    }
}
