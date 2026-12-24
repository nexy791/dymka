package com.ribsky.data.service.online.top

import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.GenericTypeIndicator
import com.google.firebase.functions.FirebaseFunctions
import com.ribsky.data.model.TopApiModel
import com.ribsky.domain.exceptions.Exceptions
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

/** The server prepares both answers, the profiles of other people are not read here: functions/ranking.js */
class TopServiceImpl(
    private val db: FirebaseDatabase,
    private val functions: FirebaseFunctions,
) : TopService {

    override suspend fun loadTop(): Result<List<TopApiModel>> = runCatching {
        // In a network without internet the request never ends
        val top = withTimeoutOrNull(REQUEST_TIMEOUT) { db.reference.root.child("top").get().await() }
            ?: throw Exceptions.NoInternetException()
        val users = top.getValue(object : GenericTypeIndicator<Map<String, TopApiModel>>() {})
            ?: throw Exceptions.UnknownException()
        users.map { (uid, user) -> user.copy(uid = uid) }
    }

    override suspend fun loadNeighbours(stars: Int, score: Int): Result<List<TopApiModel>> = runCatching {
        val result = functions.getHttpsCallable("getNeighbours")
            .withTimeout(NEIGHBOURS_TIMEOUT, TimeUnit.SECONDS)
            .call(mapOf("stars" to stars, "score" to score))
            .await()
            .data as Map<*, *>
        result.getUsers("stars", TopApiModel.Type.NEAR_STARS) + result.getUsers("tests", TopApiModel.Type.NEAR_TEST)
    }

    private fun Map<*, *>.getUsers(key: String, type: TopApiModel.Type): List<TopApiModel> =
        (this[key] as List<*>).filterIsInstance<Map<*, *>>().map { user ->
            fun getNumber(field: String) = (user[field] as? Number)?.toInt() ?: 0
            TopApiModel(
                uid = user["uid"] as String,
                name = user["name"] as? String ?: "",
                image = user["image"] as? String ?: "",
                hasPrem = user["hasPrem"] == true,
                starsCount = getNumber("starsCount"),
                score = getNumber("score"),
            ).toRow(type)
        }

    private companion object {
        const val REQUEST_TIMEOUT = 10_000L
        // Seconds, nobody waits for this answer
        const val NEIGHBOURS_TIMEOUT = 30L
    }
}
