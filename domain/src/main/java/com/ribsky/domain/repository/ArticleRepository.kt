package com.ribsky.domain.repository

import com.ribsky.domain.model.article.BaseArticleModel
import com.ribsky.domain.model.article.slider.BaseSliderModel

interface ArticleRepository {

    suspend fun loadArticles(): Result<List<BaseArticleModel>>

    suspend fun getArticles(): List<BaseArticleModel>

    suspend fun getArticle(id: String): BaseArticleModel

    suspend fun getContent(content: String): Result<BaseSliderModel>

    suspend fun isNotEmpty(): Boolean
}
