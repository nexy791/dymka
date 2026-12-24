package com.ribsky.data.service.user

import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.ribsky.billing.manager.SubManager
import com.ribsky.common.utils.internet.InternetManager
import com.ribsky.core.storage.Storage
import com.ribsky.data.model.UserApiModel
import com.ribsky.data.utils.ext.accountEmail
import com.ribsky.data.utils.moshi.Adapters
import com.ribsky.domain.exceptions.Exceptions
import com.ribsky.domain.model.award.Award
import com.ribsky.domain.model.user.BaseUserModel
import com.ribsky.domain.repository.*
import java.util.*
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

// todo refactor
class UserServiceImpl(
    private val database: FirebaseDatabase,
    private val auth: FirebaseAuth,
    private val storage: Storage,
    private val activeRepository: ActiveRepository,
    private val saveRepository: SaveRepository,
    private val subManager: SubManager,
    private val internetManager: InternetManager,
    private var botRepository: BotRepository,
    private val streakRepository: StreakRepository,
    private val bioRepository: BioRepository,
    private val blitzRepository: BlitzRepository,
    private val stressRepository: StressRepository,
    private val awardRepository: AwardRepository,
) : UserService {

    override suspend fun getUserOnline(token: String?): Result<UserApiModel?> = runCatching {
        if (internetManager.isOnline()) {
            // In a network without internet the request never ends. Only the answer has the limit:
            // null instead of a user means a new one
            val snapshot = withTimeoutOrNull(REQUEST_TIMEOUT) {
                database.reference.root.child("users").child(token!!).get().await()
            } ?: throw Exceptions.NoInternetException()
            snapshot.getValue(UserApiModel::class.java)
                ?.copy(email = auth.currentUser?.accountEmail.orEmpty())
        } else {
            throw Throwable("Offline get")
        }
    }

    override suspend fun getUserFromCache(): UserApiModel? = runCatching {
        val result = storage[KEY_USER]?.let { Adapters.user.fromJson(it) }
        result?.apply {
            val mLessons = activeRepository.getActiveLessons()
            score = activeRepository.getTestScore()
            lessons = mLessons.transformToHashMapString()
            saved = saveRepository.getWordsList().transformToHashMapString()
            lessonsCount = mLessons.size
            botTotalCount = botRepository.getTotalAnswers().toLong()
            addProgress()
        }
    }.getOrNull()

    override suspend fun setUserOnline(token: String?, user: BaseUserModel): Result<Unit> =
        runCatching {
            sendUser(token, user)
            setUserToCache(user.apply { version += 1 })
        }

    private suspend fun sendUser(token: String?, user: BaseUserModel) {
        if (!internetManager.isOnline()) throw Throwable("Offline set")
        database.reference.root.child("users").child(token!!)
            .updateChildren(
                UserApiModel.UserApiModelRequest(
                    UserApiModel(user).apply {
                        hasPrem = subManager.isSub()
                        version += 1
                        addProgress()
                    }
                ).toMap()
            ).await()
    }

    /** The progress is kept apart from the profile, in the repositories. */
    private suspend fun UserApiModel.addProgress() {
        streak = streakRepository.getCurrentStreak()
        streakLastDay = streakRepository.getStreakLastDay()
        bioLevel = bioRepository.getLevel() ?: -1
        bioGoal = bioRepository.getGoal() ?: -1
        bioFrom = bioRepository.getFrom() ?: -1
        stars = activeRepository.getStars()
        starsCount = stars.values.sum()
        blitzRecord = blitzRepository.getRecord()
        stressWords = getStressWords()
        stressCount = stressWords.size
        awards = awardRepository.getEarned().map { it.name }
    }

    override suspend fun setUserToCache(user: BaseUserModel) {
        storage[KEY_USER] = Adapters.user.toJson(
            UserApiModel(user).apply {
                hasPrem = subManager.isSub()
            }
        )

        botRepository.setDefaultTotalAnswers(user.botTotalCount.toInt())

        streakRepository.setCurrentStreak(user.streak)
        streakRepository.setStreakLastDay(user.streakLastDay)

        bioRepository.saveGoal(user.bioGoal)
        bioRepository.saveLevel(user.bioLevel)
        bioRepository.saveFrom(user.bioFrom)

        activeRepository.setTestScore(user.score)
        activeRepository.setActiveLessons(user.lessons.transformToListString())
        activeRepository.setStars(user.stars)

        // Older versions did not write these three, so the ones of the phone are kept
        blitzRepository.setRecord(maxOf(user.blitzRecord, blitzRepository.getRecord()))
        stressRepository.setLearnedWords(stressRepository.getLearnedWords() + user.stressWords)
        awardRepository.setEarned(awardRepository.getEarned() + Award.entries.filter { it.name in user.awards })

        saveRepository.setWordsList(user.saved.transformToListString())
    }

    override suspend fun sync(token: String?): Result<BaseUserModel> = runCatching {
        val user = getUserFromCache()!!
        if (internetManager.isOnline()) {
            val userOnline = getUserOnline(token!!).getOrNull()!!
            subManager.saveDiscountState(userOnline.hasDiscount)
            return@runCatching if (userOnline.version > user.version) {
                setUserToCache(userOnline)
                userOnline
            } else {
                // Otherwise a sign-out would delete the progress that was not saved
                sendUser(token, user)
                // This phone stays one version ahead of the server
                setUserToCache(user.apply { version += 2 })
                user.apply { version += 1 }
            }
        } else {
            throw Throwable("Offline sync")
        }
    }

    // Words can leave the list in a new version of the app
    private fun getStressWords(): List<String> {
        val learnedWords = stressRepository.getLearnedWords()
        return stressRepository.getWords().map { it.word }.filter { it in learnedWords }
    }

    private fun List<String>.transformToHashMapString(): Map<String, String> {
        val map = HashMap<String, String>()
        forEach { map[UUID.randomUUID().toString()] = it }
        return map
    }

    private fun Map<String, String>.transformToListString(): List<String> = values.toList()

    private companion object {
        private val KEY_USER = stringPreferencesKey("KEY_USER")
        private const val REQUEST_TIMEOUT = 10_000L
    }
}
