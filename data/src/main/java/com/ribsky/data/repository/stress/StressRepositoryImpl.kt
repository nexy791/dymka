package com.ribsky.data.repository.stress

import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.ribsky.core.storage.Storage
import com.ribsky.domain.model.stress.StressWordModel
import com.ribsky.domain.repository.StressRepository

class StressRepositoryImpl(
    private val storage: Storage,
) : StressRepository {

    override fun getWords(): List<StressWordModel> = StressWords.words

    override fun getLearnedWords(): Set<String> = storage[PREF_LEARNED].orEmpty()

    override fun setLearnedWords(words: Set<String>) {
        storage[PREF_LEARNED] = words
    }

    private companion object {
        val PREF_LEARNED = stringSetPreferencesKey("stress_learned")
    }
}
