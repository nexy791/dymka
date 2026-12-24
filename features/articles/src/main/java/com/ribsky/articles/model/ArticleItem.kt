package com.ribsky.articles.model

import com.ribsky.domain.model.article.BaseArticleModel

class ArticleItem(val article: BaseArticleModel, val isRead: Boolean)

/** @param isUpdate only the marks have changed, the list stays at its place */
class ArticleList(val items: List<ArticleItem>, val isUpdate: Boolean = false)
