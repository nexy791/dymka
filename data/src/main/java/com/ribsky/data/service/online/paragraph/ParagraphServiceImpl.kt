package com.ribsky.data.service.online.paragraph

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.ribsky.data.model.ParagraphApiModel
import com.ribsky.data.service.online.loadAll

class ParagraphServiceImpl(
    private val db: FirebaseFirestore,
) : ParagraphService {

    override suspend fun loadParagraphs(): Result<List<ParagraphApiModel>> =
        db.collection("paragraph").orderBy("id", Query.Direction.ASCENDING).loadAll()
}
