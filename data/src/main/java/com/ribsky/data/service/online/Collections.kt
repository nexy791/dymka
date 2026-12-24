package com.ribsky.data.service.online

import com.google.firebase.firestore.Query
import com.google.firebase.firestore.toObject
import kotlinx.coroutines.tasks.await

suspend inline fun <reified T : Any> Query.loadAll(): Result<List<T>> = runCatching {
    get().await().documents.map { it.toObject<T>()!! }
}
