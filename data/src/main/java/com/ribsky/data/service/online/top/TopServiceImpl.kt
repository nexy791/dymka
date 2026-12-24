package com.ribsky.data.service.online.top

import com.google.android.gms.tasks.Task
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.GenericTypeIndicator
import com.google.firebase.database.Query
import com.ribsky.data.model.TopApiModel
import com.ribsky.data.model.UserApiModel
import com.ribsky.data.service.user.UserService
import com.ribsky.domain.exceptions.Exceptions
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

class TopServiceImpl(
    private val db: FirebaseDatabase,
    private val userService: UserService,
) : TopService {

    override suspend fun loadUsers(): Result<List<TopApiModel>> {
        val user = userService.getUserFromCache()
        // In a network without internet the requests never end
        return runCatching {
            withTimeoutOrNull(REQUEST_TIMEOUT) { loadUsers(user) } ?: throw Exceptions.NoInternetException()
        }
    }

    override suspend fun loadBlitz(): Result<List<TopApiModel>> = runCatching {
        withTimeoutOrNull(REQUEST_TIMEOUT) { getBlitzQuery().get().awaitUsers(TopApiModel.Type.BLITZ) }
            ?: throw Exceptions.NoInternetException()
    }

    // Most profiles have no record yet, they are left out on the server
    private fun getBlitzQuery(): Query = orderBy("blitzRecord").startAt(1.0).limitToLast(MAX_USERS)

    private suspend fun loadUsers(user: UserApiModel?): List<TopApiModel> {
        // All of them go at the same time
        val usersScore = orderBy("score").limitToLast(MAX_USERS).get()
        val usersStreak = orderBy("streak").limitToLast(MAX_USERS).get()
        val usersHasPrem = orderBy("hasPrem").limitToLast(MAX_USERS).get()
        val usersStars = orderBy("starsCount").limitToLast(MAX_USERS).get()
        val usersBlitz = getBlitzQuery().get()
        val usersNearStars = loadNeighbours("starsCount", user?.starsCount)
        val usersNearScore = loadNeighbours("score", user?.score)

        return usersScore.awaitUsers(TopApiModel.Type.TEST) +
            usersStreak.awaitUsers(TopApiModel.Type.STREAK) +
            usersHasPrem.awaitUsers(TopApiModel.Type.PREMIUM) +
            usersStars.awaitUsers(TopApiModel.Type.STAR) +
            // The rules of the database need an index for this one, the other rankings must load without it too
            runCatching { usersBlitz.awaitUsers(TopApiModel.Type.BLITZ) }.getOrDefault(emptyList()) +
            usersNearStars.flatMap { request ->
                request.awaitUsers(TopApiModel.Type.NEAR_STARS).without(user).distinctBy { it.starsCount }
            } +
            usersNearScore.flatMap { request ->
                request.awaitUsers(TopApiModel.Type.NEAR_TEST).without(user).distinctBy { it.score }
            } +
            listOf(TopApiModel.Type.NEAR_STARS, TopApiModel.Type.NEAR_TEST)
                .mapNotNull { type -> user?.let { TopApiModel.fromUserApi(it, type) } }
    }

    private fun orderBy(key: String): Query = db.reference.root.child("users").orderByChild(key)

    /** The users just below and above the value. */
    private fun loadNeighbours(key: String, value: Int?): List<Task<DataSnapshot>> {
        val own = (value ?: 0).toDouble()
        return listOf(
            orderBy(key).endBefore(own).limitToLast(NEIGHBOURS).get(),
            orderBy(key).startAfter(own).limitToFirst(MAX_USERS).get()
        )
    }

    private suspend fun Task<DataSnapshot>.awaitUsers(type: TopApiModel.Type): List<TopApiModel> =
        await().getValue(object : GenericTypeIndicator<Map<String, TopApiModel>>() {})
            .orEmpty()
            .map { (uid, user) -> user.copy(type = type, uid = uid) }

    private fun List<TopApiModel>.without(user: UserApiModel?) =
        filter { it.name != user?.name && it.image != user?.image }

    private companion object {
        const val MAX_USERS = 50
        const val NEIGHBOURS = 5
        const val REQUEST_TIMEOUT = 10_000L
    }
}
