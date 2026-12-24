package com.ribsky.data.repository

import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.ribsky.core.storage.Storage
import com.ribsky.data.model.ActiveApiModel
import com.ribsky.data.model.StarsApiModel
import com.ribsky.data.service.offline.active.ActiveLessonDao
import com.ribsky.data.service.offline.stars.StarsLessonDao
import com.ribsky.domain.repository.ActiveRepository

class ActiveRepositoryImpl(
    private val storage: Storage,
    private val activeLessonDao: ActiveLessonDao,
    private val starsLessonDao: StarsLessonDao,
) : ActiveRepository {

    override suspend fun getTestScore(): Int = storage[ACTIVE_BOOKS] ?: 0

    override suspend fun addTestScore(count: Int) {
        storage.edit { it[ACTIVE_BOOKS] = (it[ACTIVE_BOOKS] ?: 0) + count }
    }

    override suspend fun setTestScore(count: Int) {
        storage[ACTIVE_BOOKS] = count
    }

    override suspend fun addActiveLesson(id: String) {
        activeLessonDao.insert(ActiveApiModel(id))
    }

    override suspend fun setActiveLessons(ids: List<String>) {
        activeLessonDao.insert(ids.map { ActiveApiModel(it) })
    }

    override suspend fun getActiveLessons(): List<String> = activeLessonDao.get().map { it.id }
    override suspend fun addStars(id: String, count: Int) {
        if ((starsLessonDao.get(id)?.stars ?: 0) >= count) return
        starsLessonDao.insert(StarsApiModel(id, count))
    }

    override suspend fun setStars(map: Map<String, Int>) {
        starsLessonDao.insert(map.map { StarsApiModel(it.key, it.value) })
    }

    override suspend fun getStars(): Map<String, Int> =
        starsLessonDao.get().associate { it.id to it.stars }

    override suspend fun getLastLesson(): String? = storage[LAST_LESSON]

    override suspend fun setLastLesson(id: String) {
        storage[LAST_LESSON] = id
    }

    companion object {
        private val ACTIVE_BOOKS = intPreferencesKey("active_books")
        private val LAST_LESSON = stringPreferencesKey("last_lesson")
    }
}
