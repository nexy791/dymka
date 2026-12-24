package com.ribsky.data.service.online.lesson

import com.google.firebase.firestore.FirebaseFirestore
import com.ribsky.data.model.LessonApiModel
import com.ribsky.data.service.online.loadAll

class LessonServiceImpl(
    private val db: FirebaseFirestore,
) : LessonService {

    override suspend fun loadLessons(): Result<List<LessonApiModel>> =
        db.collection("lessons").loadAll()
}
