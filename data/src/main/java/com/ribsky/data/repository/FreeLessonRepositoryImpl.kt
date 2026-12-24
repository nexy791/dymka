package com.ribsky.data.repository

import androidx.datastore.preferences.core.stringPreferencesKey
import com.ribsky.core.storage.Storage
import com.ribsky.domain.repository.FreeLessonRepository

/**
 * @param phoneStorage is not cleared with the data of the user. Every guest has a new account,
 * so neither a sign-out nor the deletion of the account may bring a second lesson
 */
class FreeLessonRepositoryImpl(
    private val phoneStorage: Storage,
) : FreeLessonRepository {

    override fun getLesson(): String? = phoneStorage[PREF_LESSON]

    override fun setLesson(id: String) {
        phoneStorage[PREF_LESSON] = id
    }

    private companion object {
        val PREF_LESSON = stringPreferencesKey("free_lesson")
    }
}
