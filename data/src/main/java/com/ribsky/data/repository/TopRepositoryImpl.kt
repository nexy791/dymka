package com.ribsky.data.repository

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.ribsky.core.storage.Storage
import com.ribsky.data.mapper.top.TopMapper
import com.ribsky.data.model.TopApiModel
import com.ribsky.data.service.offline.top.TopDao
import com.ribsky.data.service.online.top.TopService
import com.ribsky.data.service.user.UserService
import com.ribsky.domain.model.top.BaseTopModel
import com.ribsky.domain.model.top.BlitzPlace
import com.ribsky.domain.model.top.TopPlace
import com.ribsky.domain.repository.AuthRepository
import com.ribsky.domain.repository.ModerationRepository
import com.ribsky.domain.repository.TopRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

class TopRepositoryImpl(
    private val topService: TopService,
    private val topDao: TopDao,
    private val topMapper: TopMapper,
    private val userService: UserService,
    private val moderationRepository: ModerationRepository,
    private val authRepository: AuthRepository,
    private val storage: Storage,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) : TopRepository {

    private var neighbours: Job? = null

    private val saving = Mutex()

    override suspend fun loadUsers(): Result<Unit> {
        loadNeighbours()
        return loadTop()
    }

    private suspend fun loadTop(): Result<Unit> {
        val uid = authRepository.token
        return topService.loadTop().mapCatching { users ->
            val rows = TOP_TYPES.flatMap { type ->
                users.map { it.toRow(type) }.filter { it.isInTop }.sortedByDescending { it.value }.take(MAX_USERS)
            }
            saveFor(uid) { topDao.insertOnly(TOP_TYPES, rows) }
        }
    }

    /** The answer may come after a sign-out, nothing of the last user is saved then. */
    private suspend fun saveFor(uid: String?, save: suspend () -> Unit) = saving.withLock {
        if (uid == authRepository.token) save()
    }

    override suspend fun clear() {
        neighbours?.cancel()
        saving.withLock { topDao.delete() }
    }

    /** The function on the server may need a few seconds to wake up, so nobody waits for it. */
    private fun loadNeighbours() {
        if (neighbours?.isActive == true) return
        neighbours = scope.launch {
            val stars = getOwnRow(TopApiModel.Type.NEAR_STARS) ?: return@launch
            val tests = getOwnRow(TopApiModel.Type.NEAR_TEST) ?: return@launch
            topService.loadNeighbours(stars.starsCount, tests.score).onSuccess { users ->
                saveFor(stars.uid) {
                    val below = NEAR_TYPES.associateWith { getUsersBelow(it) }
                    topDao.insertOnly(NEAR_TYPES, users + stars + tests)
                    NEAR_TYPES.forEach { saveOvertakers(it, wereBelow = below.getValue(it)) }
                }
            }
        }
    }

    /** They wait here until the sheet is shown: the answer may come too late for this start of the app. */
    private suspend fun saveOvertakers(type: TopApiModel.Type, wereBelow: Set<String>) {
        val key = getOvertakersKey(type)
        val above = getUsersByType(type).takeWhile { !it.isOwn }.map { it.uid }
        storage[key] = above.filter { it in wereBelow || it in storage[key].orEmpty() }.toSet()
    }

    private fun getOvertakersKey(type: TopApiModel.Type): Preferences.Key<Set<String>> =
        if (type == TopApiModel.Type.NEAR_TEST) KEY_OVERTAKERS_BY_TESTS else KEY_OVERTAKERS_BY_STARS

    override suspend fun getUsersByScore(): List<BaseTopModel> = getRanking(TopApiModel.Type.TEST)

    override suspend fun getUsersByStreak(): List<BaseTopModel> = getRanking(TopApiModel.Type.STREAK)

    override suspend fun getUsersByPremium(): List<BaseTopModel> =
        getUsersByType(TopApiModel.Type.PREMIUM).map { topMapper.map(it) }.shuffled()

    override suspend fun getUsersByStars(): List<BaseTopModel> = getRanking(TopApiModel.Type.STAR)

    override suspend fun getUsersByBlitz(): List<BaseTopModel> = getRanking(TopApiModel.Type.BLITZ)

    override suspend fun loadBlitz(): Result<Unit> = loadTop()

    override suspend fun getBlitzPlace(): BlitzPlace? {
        updateOwnRow(TopApiModel.Type.BLITZ)
        val users = getUsersByType(TopApiModel.Type.BLITZ).filter { it.isInTop }
        val position = users.indexOfFirst { it.isOwn }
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

    private suspend fun getRanking(type: TopApiModel.Type): List<BaseTopModel> {
        updateOwnRow(type)
        return getUsersByType(type).filter { it.isInTop }.take(MAX_USERS).map { topMapper.map(it) }
    }

    /** The ranking is loaded once in a few hours, but the own result is there at once. */
    private suspend fun updateOwnRow(type: TopApiModel.Type) {
        // Alone in an empty ranking everybody would be the first
        if (isNotEmpty()) getOwnRow(type)?.let { topDao._insert(listOf(it)) }
    }

    override suspend fun getUsersForUpByTests(): List<BaseTopModel> = getUsersForUp(TopApiModel.Type.NEAR_TEST)

    override suspend fun getUsersForUpByStars(): List<BaseTopModel> = getUsersForUp(TopApiModel.Type.NEAR_STARS)

    /** The user, the one who is overtaken now and the next one above them. */
    private suspend fun getUsersForUp(type: TopApiModel.Type): List<BaseTopModel> {
        val user = getOwnRow(type) ?: return emptyList()
        val listOfUsers = getUsersByType(type)
        val userPosition = listOfUsers.indexOfFirst { it.isOwn }
        if (userPosition == -1) {
            // The server did not answer the last time
            loadNeighbours()
            return emptyList()
        }
        topDao._insert(listOf(user))
        val listOfUsersNew = getUsersByType(type)
        // Only the closest people are known, the next results may overtake all of them
        if (listOfUsersNew.indexOfFirst { it.isOwn } < FEW_USERS) loadNeighbours()
        // One test may leave several people behind, the best of them is right below the user now
        val overtaken = listOfUsers.take(userPosition).firstOrNull { it.value < user.value } ?: return emptyList()
        return createModels(user, overtaken, listOfUsersNew.getRival() ?: loadRival(type))
    }

    /** Everybody known is behind now, the next one is still on the way. Null on the first place. */
    private suspend fun loadRival(type: TopApiModel.Type): TopApiModel? {
        waitForNeighbours()
        return getUsersByType(type).getRival()
    }

    private suspend fun waitForNeighbours() = withTimeoutOrNull(NEIGHBOURS_TIMEOUT) { neighbours?.join() }

    /** The closest one above the user. */
    private fun List<TopApiModel>.getRival(): TopApiModel? = getOrNull(indexOfFirst { it.isOwn } - 1)

    override suspend fun getUsersForMoreUpByTests(): List<BaseTopModel> = getUsersForMoreUp(TopApiModel.Type.NEAR_TEST)

    override suspend fun getUsersForMoreUpByStars(): List<BaseTopModel> = getUsersForMoreUp(TopApiModel.Type.NEAR_STARS)

    /** The user, the next one above and the one below. */
    private suspend fun getUsersForMoreUp(type: TopApiModel.Type): List<BaseTopModel> {
        val user = getOwnRow(type) ?: return emptyList()
        val listOfUsers = getUsersByType(type)
        val userPosition = listOfUsers.indexOfFirst { it.isOwn }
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
        getUsersForDown(TopApiModel.Type.NEAR_TEST)

    override suspend fun getUsersForDownByStars(): List<BaseTopModel> =
        getUsersForDown(TopApiModel.Type.NEAR_STARS)

    /** The user, the one who has overtaken them and the next one above. */
    private suspend fun getUsersForDown(type: TopApiModel.Type): List<BaseTopModel> {
        // It is asked for at the start, the neighbours may still be on the way
        waitForNeighbours()
        val overtakers = storage[getOvertakersKey(type)].orEmpty()
        if (overtakers.isEmpty()) return emptyList()
        val user = getOwnRow(type) ?: return emptyList()
        val listOfUsers = getUsersByType(type)
        val userPosition = listOfUsers.indexOfFirst { it.isOwn }
        if (userPosition == -1) return emptyList()
        val nextUserPosition = listOfUsers.take(userPosition).indexOfLast { it.uid in overtakers }
        if (nextUserPosition == -1) return emptyList()
        val nextUser = listOfUsers[nextUserPosition]
        if (user.value >= nextUser.value) return emptyList()
        storage.edit {
            it.remove(KEY_OVERTAKERS_BY_TESTS)
            it.remove(KEY_OVERTAKERS_BY_STARS)
        }
        return createModels(user, nextUser, listOfUsers.getOrNull(nextUserPosition - 1))
    }

    override suspend fun getPlaceByStars(newStars: Int): TopPlace? {
        val user = getOwnRow(TopApiModel.Type.STAR) ?: return null
        val others = getUsersByType(TopApiModel.Type.STAR).filterNot { it.isOwn }
        if (others.isEmpty()) return null
        // A full list of other people says nothing about the places below it
        val isWhole = topDao.get().count { it.type == TopApiModel.Type.STAR && !it.isOwn } < MAX_USERS
        fun getPlace(stars: Int): Int? {
            val above = others.count { it.starsCount > stars }
            return (above + 1).takeIf { isWhole || above < others.size }
        }
        return getPlace(user.starsCount)?.let { TopPlace(it, oldPlace = getPlace(user.starsCount - newStars)) }
    }

    private fun createModels(user: TopApiModel, nextUser: TopApiModel, otherUser: TopApiModel?): List<BaseTopModel> =
        listOfNotNull(user, nextUser, otherUser).map { topMapper.map(it) }

    override suspend fun getUser(id: Int): BaseTopModel? = topDao.get(id)?.let { topMapper.map(it) }

    override suspend fun isNotEmpty(): Boolean = topDao.get().any { it.type in TOP_TYPES && !it.isOwn }

    /** The user as the phone knows them: the server gets the progress only at the next start. */
    private suspend fun getOwnRow(type: TopApiModel.Type): TopApiModel? = withContext(Dispatchers.IO) {
        val uid = authRepository.token ?: return@withContext null
        userService.getUserFromCache()?.let { TopApiModel.fromUserApi(it, type, uid) }
    }

    private val TopApiModel.isOwn: Boolean get() = uid == authRepository.token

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

    private val TopApiModel.isInTop: Boolean
        get() = if (type == TopApiModel.Type.PREMIUM) hasPrem else value > 0

    private suspend fun getUsersBelow(type: TopApiModel.Type): Set<String> {
        val listOfUsers = getUsersByType(type)
        val userPosition = listOfUsers.indexOfFirst { it.isOwn }
        if (userPosition == -1) return emptySet()
        return listOfUsers.drop(userPosition + 1).map { it.uid }.toSet()
    }

    private companion object {
        // functions/ranking.js finds as many
        const val MAX_USERS = 100
        const val FEW_USERS = 3
        const val NEIGHBOURS_TIMEOUT = 2_000L

        val TOP_TYPES = listOf(
            TopApiModel.Type.TEST,
            TopApiModel.Type.STREAK,
            TopApiModel.Type.PREMIUM,
            TopApiModel.Type.STAR,
            TopApiModel.Type.BLITZ,
        )
        val NEAR_TYPES = listOf(TopApiModel.Type.NEAR_STARS, TopApiModel.Type.NEAR_TEST)

        val KEY_OVERTAKERS_BY_TESTS = stringSetPreferencesKey("overtakers_by_tests")
        val KEY_OVERTAKERS_BY_STARS = stringSetPreferencesKey("overtakers_by_stars")
    }
}
