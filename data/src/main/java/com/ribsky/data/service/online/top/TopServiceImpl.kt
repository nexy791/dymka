package com.ribsky.data.service.online.top

import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.GenericTypeIndicator
import com.ribsky.data.model.TopApiModel
import com.ribsky.data.service.user.UserService
import kotlinx.coroutines.tasks.await

class TopServiceImpl(
    private val db: FirebaseDatabase,
    private val userService: UserService,
) : TopService {

    override suspend fun loadUsers(): Result<List<TopApiModel>> {
        val user = userService.getUserFromCache()
        val score = (user?.score ?: 0).toDouble()
        val starsCount = (user?.starsCount ?: 0).toDouble()
        val users = mutableListOf<TopApiModel>()
        val type = object : GenericTypeIndicator<Map<String, TopApiModel>>() {}
        val usersResult = runCatching {
            val usersScore =
                db.reference.root.child("users").orderByChild("score").limitToLast(50).get()
            val usersStreak =
                db.reference.root.child("users").orderByChild("streak").limitToLast(50).get()
            val usersHasPrem =
                db.reference.root.child("users").orderByChild("hasPrem").limitToLast(50).get()
            val usersStars =
                db.reference.root.child("users").orderByChild("starsCount").limitToLast(50).get()

            // Most profiles have no record yet, they are left out on the server
            val usersBlitz =
                db.reference.root.child("users").orderByChild("blitzRecord").startAt(1.0).limitToLast(50).get()

            val usersStarEnd = db.reference.root.child("users").orderByChild("starsCount")
                .endBefore(starsCount)
                .limitToLast(5).get()

            val usersStarStart = db.reference.root.child("users").orderByChild("starsCount")
                .startAfter(starsCount)
                .limitToFirst(50).get()

            val usersScoreEnd = db.reference.root.child("users").orderByChild("score")
                .endBefore(score)
                .limitToLast(5).get()

            val usersScoreStart = db.reference.root.child("users").orderByChild("score")
                .startAfter(score)
                .limitToFirst(50).get()

            users.addAll(
                usersScore.await()
                    .getValue(type).toUsers(TopApiModel.Type.TEST)
            )
            users.addAll(
                usersStreak.await()
                    .getValue(type).toUsers(TopApiModel.Type.STREAK)
            )
            users.addAll(
                usersHasPrem.await()
                    .getValue(type).toUsers(TopApiModel.Type.PREMIUM)
            )
            users.addAll(
                usersStars.await()
                    .getValue(type).toUsers(TopApiModel.Type.STAR)
            )

            // The rules of the database need an index for this one, the other rankings must load without it too
            runCatching { usersBlitz.await().getValue(type) }.onSuccess {
                users.addAll(it.toUsers(TopApiModel.Type.BLITZ))
            }

            users.addAll(
                usersStarEnd.await()
                    .getValue(type).toUsers(TopApiModel.Type.NEAR_STARS)
                    .filter { it.name != user?.name && it.image != user?.image }
                    .distinctBy { it.starsCount }
            )
            users.addAll(
                usersStarStart.await()
                    .getValue(type).toUsers(TopApiModel.Type.NEAR_STARS)
                    .filter { it.name != user?.name && it.image != user?.image }
                    .distinctBy { it.starsCount }
            )

            users.addAll(
                usersScoreEnd.await()
                    .getValue(type).toUsers(TopApiModel.Type.NEAR_TEST)
                    .filter { it.name != user?.name && it.image != user?.image }
                    .distinctBy { it.score }
            )

            users.addAll(
                usersScoreStart.await()
                    .getValue(type).toUsers(TopApiModel.Type.NEAR_TEST)
                    .filter { it.name != user?.name && it.image != user?.image }
                    .distinctBy { it.score }
            )

            user?.let {
                users.add(TopApiModel.fromUserApi(it, TopApiModel.Type.NEAR_STARS))
                users.add(TopApiModel.fromUserApi(it, TopApiModel.Type.NEAR_TEST))
            }
            users
        }
        return usersResult
    }

    private fun Map<String, TopApiModel>?.toUsers(type: TopApiModel.Type): List<TopApiModel> =
        orEmpty().map { (uid, user) -> user.copy(type = type, uid = uid) }
}
