package com.ribsky.data.repository

import com.ribsky.data.mapper.top.TopMapper
import com.ribsky.data.model.TopApiModel
import com.ribsky.data.model.UserApiModel
import com.ribsky.data.service.offline.top.TopDao
import com.ribsky.data.service.online.top.TopService
import com.ribsky.data.service.user.UserService
import com.ribsky.domain.model.top.BaseTopModel
import com.ribsky.domain.model.top.BlitzPlace
import com.ribsky.domain.model.top.TopPlace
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

    override suspend fun getUsersByScore(): List<BaseTopModel> = getModels(TopApiModel.Type.TEST)

    override suspend fun getUsersByStreak(): List<BaseTopModel> = getModels(TopApiModel.Type.STREAK)

    override suspend fun getUsersByPremium(): List<BaseTopModel> = getModels(TopApiModel.Type.PREMIUM).shuffled()

    override suspend fun getUsersByStars(): List<BaseTopModel> = getModels(TopApiModel.Type.STAR)

    override suspend fun getUsersByBlitz(): List<BaseTopModel> {
        updateOwnRecord()
        return getModels(TopApiModel.Type.BLITZ).take(MAX_USERS)
    }

    override suspend fun loadBlitz(): Result<Unit> =
        topService.loadBlitz().mapCatching { topDao.insertOnly(TopApiModel.Type.BLITZ, it) }

    override suspend fun getBlitzPlace(): BlitzPlace? {
        updateOwnRecord()
        val user = getCurrentUser() ?: return null
        val users = getUsersByType(TopApiModel.Type.BLITZ)
        val position = users.indexOfFirst { it.checkIsUser(user) }
        if (position == -1) return null
        val own = users[position]
        // Below the shown ranking nobody knows who else is there, so the way leads to its last place
        val next = users.getOrNull(minOf(position, MAX_USERS) - 1)
        return BlitzPlace(
            place = (position + 1).takeIf { it <= MAX_USERS },
            // The same record is not enough, and with one more all the people with this record stay behind
            nextPlace = next?.let { users.count { user -> user.value > it.value } + 1 },
            missing = next?.let { it.value - own.value + 1 } ?: 0,
            image = own.image
        )
    }

    private suspend fun getModels(type: TopApiModel.Type): List<BaseTopModel> =
        getUsersByType(type).map { topMapper.map(it) }

    /** The ranking is loaded once in a few hours, but the own new record is there at once. */
    private suspend fun updateOwnRecord() {
        val user = getCurrentUser()?.takeIf { it.blitzRecord > 0 } ?: return
        val own = getUsersByType(TopApiModel.Type.BLITZ).firstOrNull { it.checkIsUser(user) }
        if (own?.blitzRecord == user.blitzRecord) return
        val model = own?.copy(blitzRecord = user.blitzRecord)
            ?: TopApiModel.fromUserApi(user, TopApiModel.Type.BLITZ)
        topDao._insert(listOf(model))
    }

    override suspend fun getUsersForUpByTests(): List<BaseTopModel> = getUsersForUp(TopApiModel.Type.NEAR_TEST)

    override suspend fun getUsersForUpByStars(): List<BaseTopModel> = getUsersForUp(TopApiModel.Type.NEAR_STARS)

    /** The user, the one who is overtaken now and the next one above them. */
    private suspend fun getUsersForUp(type: TopApiModel.Type): List<BaseTopModel> {
        val user = getCurrentUser()?.let { TopApiModel.fromUserApi(it, type) } ?: return emptyList()
        val listOfUsers = getUsersByType(type)
        val userPosition = listOfUsers.indexOfFirst { it.isSameUser(user) }
        if (userPosition == -1) return emptyList()
        topDao._insert(listOfUsers.map { if (it.isSameUser(user)) it.withValueOf(user) else it })
        val nextUser = listOfUsers.getOrNull(userPosition - 1) ?: return emptyList()
        if (user.value <= nextUser.value) return emptyList()
        val listOfUsersNew = getUsersByType(type)
        val userPositionNew = listOfUsersNew.indexOfFirst { it.isSameUser(user) }
        return createModels(user, nextUser, listOfUsersNew.getOrNull(userPositionNew - 1))
    }

    override suspend fun getUsersForMoreUpByTests(): List<BaseTopModel> = getUsersForMoreUp(TopApiModel.Type.NEAR_TEST)

    override suspend fun getUsersForMoreUpByStars(): List<BaseTopModel> = getUsersForMoreUp(TopApiModel.Type.NEAR_STARS)

    /** The user, the next one above and the one below. */
    private suspend fun getUsersForMoreUp(type: TopApiModel.Type): List<BaseTopModel> {
        val user = getCurrentUser()?.let { TopApiModel.fromUserApi(it, type) } ?: return emptyList()
        val listOfUsers = getUsersByType(type)
        val userPosition = listOfUsers.indexOfFirst { it.isSameUser(user) }
        if (userPosition == -1) return emptyList()
        val nextUser = listOfUsers.getOrNull(userPosition - 1) ?: return emptyList()
        if (user.value >= nextUser.value) return emptyList()
        return createModels(
            user,
            nextUser,
            listOfUsers.getOrNull(userPosition + 1)?.takeIf { it.value != user.value }
        )
    }

    override suspend fun getUsersForDownByTests(): List<BaseTopModel> =
        getUsersForDown(TopApiModel.Type.NEAR_TEST, overtakersByTests)

    override suspend fun getUsersForDownByStars(): List<BaseTopModel> =
        getUsersForDown(TopApiModel.Type.NEAR_STARS, overtakersByStars)

    /** The user, the one who has overtaken them and the next one above. */
    private suspend fun getUsersForDown(type: TopApiModel.Type, overtakers: Set<String>): List<BaseTopModel> {
        if (overtakers.isEmpty()) return emptyList()
        val user = getCurrentUser()?.let { TopApiModel.fromUserApi(it, type) } ?: return emptyList()
        val listOfUsers = getUsersByType(type)
        val userPosition = listOfUsers.indexOfFirst { it.isSameUser(user) }
        if (userPosition == -1) return emptyList()
        val nextUserPosition = listOfUsers.take(userPosition).indexOfLast { it.uid in overtakers }
        if (nextUserPosition == -1) return emptyList()
        val nextUser = listOfUsers[nextUserPosition]
        if (user.value >= nextUser.value) return emptyList()
        overtakersByTests = emptySet()
        overtakersByStars = emptySet()
        return createModels(user, nextUser, listOfUsers.getOrNull(nextUserPosition - 1))
    }

    override suspend fun getPlaceByStars(newStars: Int): TopPlace? {
        val user = getCurrentUser() ?: return null
        val users = getUsersByType(TopApiModel.Type.STAR)
        val others = users.filterNot { it.checkIsUser(user) }
        if (others.isEmpty()) return null
        // A full list without the user says nothing about the places below it
        val isWhole = others.size < users.size || topDao.get().count { it.type == TopApiModel.Type.STAR } < MAX_USERS
        fun getPlace(stars: Int): Int? {
            val above = others.count { it.starsCount > stars }
            return (above + 1).takeIf { isWhole || above < others.size }
        }
        return getPlace(user.starsCount)?.let { TopPlace(it, oldPlace = getPlace(user.starsCount - newStars)) }
    }

    private fun createModels(user: TopApiModel, nextUser: TopApiModel, otherUser: TopApiModel?): List<BaseTopModel> =
        listOfNotNull(user, nextUser, otherUser).map { topMapper.map(it) }


    override suspend fun getUser(id: Int): BaseTopModel = topMapper.map(topDao.get(id))

    override suspend fun isNotEmpty(): Boolean = topDao.getFirst() != null


    private suspend fun getCurrentUser(): UserApiModel? =
        withContext(Dispatchers.IO) { userService.getUserFromCache() }

    private suspend fun getVisibleUsers(): List<TopApiModel> {
        val blockedUsers = moderationRepository.blockedUsers.value.map { it.uid }.toSet()
        return topDao.get().filter { it.uid !in blockedUsers }
    }

    private suspend fun getUsersByType(type: TopApiModel.Type): List<TopApiModel> =
        getVisibleUsers().filter { it.type == type }.sortedByDescending { it.value }

    /** The number that the users of this ranking are compared by. */
    private val TopApiModel.value: Int
        get() = when (type) {
            TopApiModel.Type.TEST, TopApiModel.Type.NEAR_TEST -> score
            TopApiModel.Type.LESSON, TopApiModel.Type.STAR, TopApiModel.Type.NEAR_STARS -> starsCount
            TopApiModel.Type.STREAK -> streak
            TopApiModel.Type.BLITZ -> blitzRecord
            TopApiModel.Type.PREMIUM, null -> 0
        }

    private fun TopApiModel.withValueOf(user: TopApiModel): TopApiModel =
        if (type == TopApiModel.Type.NEAR_TEST) copy(score = user.score) else copy(starsCount = user.starsCount)

    private fun TopApiModel.isSameUser(user: TopApiModel): Boolean = name == user.name && image == user.image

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
