package com.ribsky.data.service.online.article

import com.google.firebase.firestore.FirebaseFirestore
import com.ribsky.data.model.ArticleApiModel
import com.ribsky.data.service.online.loadAll

class ArticleServiceImpl(
    private val db: FirebaseFirestore,
): ArticleService {
    override suspend fun loadArticles(): Result<List<ArticleApiModel>> =
        db.collection("articles").loadAll()

}
