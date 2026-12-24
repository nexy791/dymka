package com.ribsky.data.service.user

import android.content.SharedPreferences
import androidx.core.content.edit
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.ribsky.billing.manager.SubManager
import com.ribsky.common.utils.internet.InternetManager
import com.ribsky.data.model.UserApiModel
import com.ribsky.data.utils.ext.accountEmail
import com.ribsky.data.utils.moshi.Adapters
import com.ribsky.domain.model.user.BaseUserModel
import com.ribsky.domain.repository.*
import kotlinx.coroutines.tasks.await
import java.util.*

// todo refactor
class UserServiceImpl(
    private val database: FirebaseDatabase,
    private val auth: FirebaseAuth,
    private val sharedPreferences: SharedPreferences,
    private val activeRepository: ActiveRepository,
    private val saveRepository: SaveRepository,
    private val subManager: SubManager,
    private val internetManager: InternetManager,
    private var botRepository: BotRepository,
    private val streakRepository: StreakRepository,
    private val bioRepository: BioRepository,
    private val blitzRepository: BlitzRepository,
    private val stressRepository: StressRepository,
) : UserService {

    override suspend fun getUserOnline(token: String?): Result<UserApiModel?> = runCatching {
        if (internetManager.isOnline()) {
            database.reference.root.child("users").child(token!!).get().await()
                .getValue(UserApiModel::class.java)
                ?.copy(email = auth.currentUser?.accountEmail.orEmpty())
        } else {
            throw Throwable("Offline get")
        }
    }

    override suspend fun getUserFromCache(): UserApiModel? = runCatching {
        val json = sharedPreferences.getString(KEY_USER, null)
        val result = json?.let { Adapters.user.fromJson(it) }
        result?.apply {
            val mLessons = activeRepository.getActiveLessons()
            score = activeRepository.getTestScore()
            lessons = mLessons.transformToHashMapString()
            saved = saveRepository.getWordsList().transformToHashMapString()
            lessonsCount = mLessons.size
            botTotalCount = botRepository.getTotalAnswers().toLong()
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
                UserApiModel.UserApiModelRequest(user).apply {
                    hasPrem = subManager.isSub()
                    version += 1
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
                }.toMap()
            ).await()
    }

    override suspend fun setUserToCache(user: BaseUserModel) {
        sharedPreferences.edit {
            val json = Adapters.user.toJson(
                UserApiModel(user).apply {
                    hasPrem = subManager.isSub()
                }
            )
            putString(KEY_USER, json)
        }

        botRepository.setDefaultTotalAnswers(user.botTotalCount.toInt())

        streakRepository.setCurrentStreak(user.streak)
        streakRepository.setStreakLastDay(user.streakLastDay)

        bioRepository.saveGoal(user.bioGoal)
        bioRepository.saveLevel(user.bioLevel)
        bioRepository.saveFrom(user.bioFrom)

        activeRepository.setTestScore(user.score)
        activeRepository.setActiveLessons(user.lessons.transformToListString())
        activeRepository.setStars(user.stars)

        // Older versions did not write these two, so the ones of the phone are kept
        blitzRepository.setRecord(maxOf(user.blitzRecord, blitzRepository.getRecord()))
        stressRepository.setLearnedWords(stressRepository.getLearnedWords() + user.stressWords)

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
        private const val KEY_USER = "KEY_USER"
    }
}
