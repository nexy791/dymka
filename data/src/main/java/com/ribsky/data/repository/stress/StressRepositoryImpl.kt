package com.ribsky.data.repository.stress

import android.content.SharedPreferences
import androidx.core.content.edit
import com.ribsky.domain.model.stress.StressWordModel
import com.ribsky.domain.repository.StressRepository

class StressRepositoryImpl(
    private val sharedPreferences: SharedPreferences,
) : StressRepository {

    override fun getWords(): List<StressWordModel> = StressWords.words

    override fun getLearnedWords(): Set<String> =
        sharedPreferences.getStringSet(PREF_LEARNED, null).orEmpty().toSet()

    override fun setLearnedWords(words: Set<String>) {
        sharedPreferences.edit { putStringSet(PREF_LEARNED, words) }
    }

    private companion object {
        const val PREF_LEARNED = "stress_learned"
    }
}
