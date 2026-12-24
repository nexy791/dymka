package com.ribsky.data.repository.stress

import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.ribsky.core.storage.Storage
import com.ribsky.data.model.StressWordsApiModel
import com.ribsky.data.service.file.FileService
import com.ribsky.data.service.file.readContent
import com.ribsky.data.utils.moshi.Adapters
import com.ribsky.domain.model.stress.StressSet
import com.ribsky.domain.model.stress.StressWordModel
import com.ribsky.domain.repository.StressRepository

class StressRepositoryImpl(
    private val storage: Storage,
    private val fileService: FileService,
) : StressRepository {

    // Several screens need the words, the file is read once
    @Volatile
    private var words: List<StressWordModel>? = null

    override val content: String = CONTENT

    override suspend fun getWords(): Result<List<StressWordModel>> {
        words?.let { return Result.success(it) }
        return fileService.readContent(CONTENT, Adapters.stressWords)
            .mapCatching { file -> file.toWords().also { check(it.isNotEmpty()) { "Немає слів" } } }
            .onSuccess { words = it }
    }

    private fun StressWordsApiModel.toWords(): List<StressWordModel> =
        (exam.map { it to StressSet.EXAM } + extended.map { it to StressSet.EXTENDED })
            .map { (word, set) -> StressWordModel(word.lowercase(), word.indexOfFirst(Char::isUpperCase), set) }
            .filter { it.stress >= 0 }
            .distinctBy { it.word }

    override fun getLearnedWords(): Set<String> = storage[PREF_LEARNED].orEmpty()

    override fun setLearnedWords(words: Set<String>) {
        storage[PREF_LEARNED] = words
    }

    override fun getSets(): Set<StressSet>? =
        storage[PREF_SETS]?.mapNotNull { name -> StressSet.entries.find { it.name == name } }?.toSet()

    override fun setSets(sets: Set<StressSet>) {
        storage[PREF_SETS] = sets.map { it.name }.toSet()
    }

    private companion object {
        const val CONTENT = "gs://dymka-ua.appspot.com/words/stress.json"

        val PREF_LEARNED = stringSetPreferencesKey("stress_learned")
        val PREF_SETS = stringSetPreferencesKey("stress_sets")
    }
}
