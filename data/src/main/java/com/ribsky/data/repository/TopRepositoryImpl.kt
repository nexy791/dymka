package com.ribsky.data.repository

import com.ribsky.data.mapper.top.TopMapper
import com.ribsky.data.model.TopApiModel
import com.ribsky.data.model.UserApiModel
import com.ribsky.data.service.offline.top.TopDao
import com.ribsky.data.service.online.top.TopService
import com.ribsky.data.service.user.UserService
import com.ribsky.domain.model.top.BaseTopModel
import com.ribsky.domain.repository.ModerationRepository
import com.ribsky.domain.repository.TopRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TopRepositoryImpl(
    private val topService: TopService,
    private val topDao: TopDao,
    private val topMapper: TopMapper,
    private val userService: UserService,
    private val moderationRepository: ModerationRepository,
) : TopRepository {

    // Users who were below the user before the last load and are above now
    private var overtakersByTests: Set<String> = emptySet()
    private var overtakersByStars: Set<String> = emptySet()

    override suspend fun loadUsers(): Result<List<BaseTopModel>> {
        val result = topService.loadUsers()
        result.onSuccess {
            val belowByTests = getUsersBelow(TopApiModel.Type.NEAR_TEST)
            val belowByStars = getUsersBelow(TopApiModel.Type.NEAR_STARS)
            topDao.insert(it)
            overtakersByTests = belowByTests - getUsersBelow(TopApiModel.Type.NEAR_TEST)
            overtakersByStars = belowByStars - getUsersBelow(TopApiModel.Type.NEAR_STARS)
        }
        return result.mapCatching { list -> list.map { topMapper.map(it) } }
    }

    override suspend fun getUsersByScore(): List<BaseTopModel> {
        val list = getVisibleUsers().filter { it.type == TopApiModel.Type.TEST }
        return list.map { topMapper.map(it) }.sortedByDescending { it.score }
    }

    override suspend fun getUsersByStreak(): List<BaseTopModel> {
        val list = getVisibleUsers().filter { it.type == TopApiModel.Type.STREAK }
        return list.map { topMapper.map(it) }.sortedByDescending { it.streak }
    }

    override suspend fun getUsersByPremium(): List<BaseTopModel> {
        val list = getVisibleUsers().filter { it.type == TopApiModel.Type.PREMIUM }
        return list.map { topMapper.map(it) }.shuffled()
    }

    override suspend fun getUsersByStars(): List<BaseTopModel> {
        val list = getVisibleUsers().filter { it.type == TopApiModel.Type.STAR }
        return list.map { topMapper.map(it) }.sortedByDescending { it.starsCount }
    }

    override suspend fun getUsersByBlitz(): List<BaseTopModel> {
        updateOwnRecord()
        return getUsersByType(TopApiModel.Type.BLITZ).take(MAX_USERS).map { topMapper.map(it) }
    }

    /** The ranking is loaded once in a few hours, but the own new record is there at once. */
    private suspend fun updateOwnRecord() {
        val user = getCurrentUser()?.takeIf { it.blitzRecord > 0 } ?: return
        val own = getUsersByType(TopApiModel.Type.BLITZ).firstOrNull { it.checkIsUser(user) }
        if (own?.blitzRecord == user.blitzRecord) return
        val model = own?.copy(blitzRecord = user.blitzRecord)
            ?: TopApiModel.fromUserApi(user, TopApiModel.Type.BLITZ)
        topDao._insert(listOf(model))
    }

    override suspend fun getUsersForUpByTests(): List<BaseTopModel> {
        val user = getCurrentUser() ?: return emptyList()

        val listOfUsers = getUsersByType(TopApiModel.Type.NEAR_TEST)

        val userPosition = listOfUsers.indexOfFirst { it.checkIsUser(user) }
        if (userPosition == -1) return emptyList()

        topDao._insert(
            listOfUsers.map {
                if (it.checkIsUser(user)) it.copy(score = user.score)
                else it
            }
        )

        val nextUser = listOfUsers.getOrNull(userPosition - 1) ?: return emptyList()

        val result = (user.score > nextUser.score)
        return if (result) {

            val listOfUsersNew = getUsersByType(TopApiModel.Type.NEAR_TEST)

            val userPositionNew =
                listOfUsersNew.indexOfFirst { it.checkIsUser(user) }

            val futureUser = listOfUsersNew.getOrNull(userPositionNew - 1)

            val list = mutableListOf<BaseTopModel>().apply {
                add(topMapper.map(TopApiModel.fromUserApi(user, TopApiModel.Type.NEAR_TEST)))
                add(topMapper.map(nextUser))
                futureUser?.let { add(topMapper.map(it)) }
            }
            list
        } else {
            emptyList()
        }

    }

    override suspend fun getUsersForUpByStars(): List<BaseTopModel> {
        val user = getCurrentUser() ?: return emptyList()

        val listOfUsers = getUsersByType(TopApiModel.Type.NEAR_STARS)

        val userPosition = listOfUsers.indexOfFirst { it.checkIsUser(user) }
        if (userPosition == -1) return emptyList()

        topDao._insert(
            listOfUsers.map {
                if (it.checkIsUser(user)) it.copy(starsCount = user.starsCount)
                else it
            }
        )

        val nextUser = listOfUsers.getOrNull(userPosition - 1) ?: return emptyList()

        val result = (user.starsCount > nextUser.starsCount)
        return if (result) {

            val listOfUsersNew = getUsersByType(TopApiModel.Type.NEAR_STARS)

            val userPositionNew =
                listOfUsersNew.indexOfFirst { it.checkIsUser(user) }

            val futureUser = listOfUsersNew.getOrNull(userPositionNew - 1)

            val list = mutableListOf<BaseTopModel>().apply {
                add(topMapper.map(TopApiModel.fromUserApi(user, TopApiModel.Type.NEAR_STARS)))
                add(topMapper.map(nextUser))
                futureUser?.let { add(topMapper.map(it)) }
            }
            list
        } else {
            emptyList()
        }
    }

    override suspend fun getUsersForMoreUpByTests(): List<BaseTopModel> {
        val user = getCurrentUser() ?: return emptyList()
        val listOfUsers = getUsersByType(TopApiModel.Type.NEAR_TEST)

        val userPosition = listOfUsers.indexOfFirst { it.checkIsUser(user) }
        if (userPosition == -1) return emptyList()

        val nextUser = listOfUsers.getOrNull(userPosition - 1) ?: return emptyList()
        val prevUser = listOfUsers.getOrNull(userPosition + 1)
        val result = (user.score < nextUser.score)

        return if (result) {
            val list = mutableListOf<BaseTopModel>().apply {
                add(topMapper.map(TopApiModel.fromUserApi(user, TopApiModel.Type.NEAR_TEST)))
                add(topMapper.map(nextUser))
                prevUser?.let { if (it.score != user.score) add(topMapper.map(it)) }
            }
            return list
        } else {
            emptyList()
        }
    }

    override suspend fun getUsersForMoreUpByStars(): List<BaseTopModel> {
        val user = getCurrentUser() ?: return emptyList()
        val listOfUsers = getUsersByType(TopApiModel.Type.NEAR_STARS)

        val userPosition = listOfUsers.indexOfFirst { it.checkIsUser(user) }
        if (userPosition == -1) return emptyList()

        val nextUser = listOfUsers.getOrNull(userPosition - 1) ?: return emptyList()
        val prevUser = listOfUsers.getOrNull(userPosition + 1)
        val result = (user.starsCount < nextUser.starsCount)

        return if (result) {
            val list = mutableListOf<BaseTopModel>().apply {
                add(topMapper.map(TopApiModel.fromUserApi(user, TopApiModel.Type.NEAR_STARS)))
                add(topMapper.map(nextUser))
                prevUser?.let { if (it.starsCount != user.starsCount) add(topMapper.map(it)) }
            }
            return list
        } else {
            emptyList()
        }
    }

    override suspend fun getUsersForDownByTests(): List<BaseTopModel> {
        if (overtakersByTests.isEmpty()) return emptyList()
        val user = getCurrentUser() ?: return emptyList()
        val listOfUsers = getUsersByType(TopApiModel.Type.NEAR_TEST)

        val userPosition = listOfUsers.indexOfFirst { it.checkIsUser(user) }
        if (userPosition == -1) return emptyList()

        val nextUserPosition = listOfUsers.take(userPosition).indexOfLast { it.uid in overtakersByTests }
        if (nextUserPosition == -1) return emptyList()

        val nextUser = listOfUsers[nextUserPosition]
        val futureUser = listOfUsers.getOrNull(nextUserPosition - 1)
        val result = (user.score < nextUser.score)

        return if (result) {
            val list = mutableListOf<BaseTopModel>().apply {
                add(topMapper.map(TopApiModel.fromUserApi(user, TopApiModel.Type.NEAR_TEST)))
                add(topMapper.map(nextUser))
                futureUser?.let { add(topMapper.map(it)) }
            }
            overtakersByTests = emptySet()
            overtakersByStars = emptySet()
            return list
        } else {
            emptyList()
        }
    }

    override suspend fun getUsersForDownByStars(): List<BaseTopModel> {
        if (overtakersByStars.isEmpty()) return emptyList()
        val user = getCurrentUser() ?: return emptyList()
        val listOfUsers = getUsersByType(TopApiModel.Type.NEAR_STARS)

        val userPosition = listOfUsers.indexOfFirst { it.checkIsUser(user) }
        if (userPosition == -1) return emptyList()

        val nextUserPosition = listOfUsers.take(userPosition).indexOfLast { it.uid in overtakersByStars }
        if (nextUserPosition == -1) return emptyList()

        val nextUser = listOfUsers[nextUserPosition]
        val futureUser = listOfUsers.getOrNull(nextUserPosition - 1)
        val result = (user.starsCount < nextUser.starsCount)

        return if (result) {
            val list = mutableListOf<BaseTopModel>().apply {
                add(topMapper.map(TopApiModel.fromUserApi(user, TopApiModel.Type.NEAR_STARS)))
                add(topMapper.map(nextUser))
                futureUser?.let { add(topMapper.map(it)) }
            }
            overtakersByTests = emptySet()
            overtakersByStars = emptySet()
            return list
        } else {
            emptyList()
        }
    }


    override suspend fun getUser(id: Int): BaseTopModel = topMapper.map(topDao.get(id))

    override suspend fun isNotEmpty(): Boolean = topDao.getFirst() != null


    private suspend fun getCurrentUser(): UserApiModel? =
        withContext(Dispatchers.IO) { userService.getUserFromCache() }

    private suspend fun getVisibleUsers(): List<TopApiModel> {
        val blockedUsers = moderationRepository.blockedUsers.value.map { it.uid }.toSet()
        return topDao.get().filter { it.uid !in blockedUsers }
    }

    private suspend fun getUsersByType(type: TopApiModel.Type): List<TopApiModel> {
        val list = getVisibleUsers().filter { it.type == type }
        return list.sortedByDescending {
            when (type) {
                TopApiModel.Type.TEST -> it.score
                TopApiModel.Type.LESSON -> it.starsCount
                TopApiModel.Type.STREAK -> it.streak
                TopApiModel.Type.STAR -> it.starsCount
                TopApiModel.Type.NEAR_STARS -> it.starsCount
                TopApiModel.Type.NEAR_TEST -> it.score
                TopApiModel.Type.PREMIUM -> 0
                TopApiModel.Type.BLITZ -> it.blitzRecord
            }
        }
    }

    private suspend fun getUsersBelow(type: TopApiModel.Type): Set<String> {
        val user = getCurrentUser() ?: return emptySet()
        val listOfUsers = getUsersByType(type)
        val userPosition = listOfUsers.indexOfFirst { it.checkIsUser(user) }
        if (userPosition == -1) return emptySet()
        return listOfUsers.drop(userPosition + 1).map { it.uid }.filter { it.isNotEmpty() }.toSet()
    }

    private fun TopApiModel.checkIsUser(user: UserApiModel): Boolean =
        this.name == user.name && this.image == user.image

    private companion object {
        const val MAX_USERS = 50
    }
}
