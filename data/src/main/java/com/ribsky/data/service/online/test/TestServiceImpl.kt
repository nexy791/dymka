package com.ribsky.data.service.online.test

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.ribsky.data.model.TestApiModel
import com.ribsky.data.service.online.loadAll

class TestServiceImpl(
    private val db: FirebaseFirestore,
) : TestService {

    override suspend fun loadTests(): Result<List<TestApiModel>> =
        db.collection("books").orderBy("id", Query.Direction.ASCENDING).loadAll()
}
