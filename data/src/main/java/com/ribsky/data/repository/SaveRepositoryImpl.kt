package com.ribsky.data.repository

import androidx.datastore.preferences.core.stringPreferencesKey
import com.ribsky.billing.manager.SubManager
import com.ribsky.core.storage.Storage
import com.ribsky.data.utils.moshi.Adapters
import com.ribsky.domain.repository.SaveRepository

class SaveRepositoryImpl(
    private val storage: Storage,
    private val subManager: SubManager,
) : SaveRepository {

    override fun isWordAdded(wordId: String): Boolean = wordId in getWordsList()

    override fun addWord(wordId: String) {
        addWordShared(wordId)
    }

    override fun setWordsList(words: List<String>) {
        saveWordsList(words)
    }

    override fun deleteWord(wordId: String) {
        deleteWordShared(wordId)
    }

    override fun getWordsList(): List<String> {
        val json = storage[KEY_WORDS].orEmpty()
        return runCatching {
            val model = Adapters.saved.fromJson(json)!!
            model
        }.getOrNull() ?: emptyList()
    }

    override fun getWordsIds(): List<String> = getWordsList()

    override fun getLimit(): Int? = if (subManager.isSub()) null else FREE_WORDS

    private fun addWordShared(wordId: String) {
        val list = getWordsList().toMutableList()
        list.add(wordId)
        saveWordsList(list)
    }

    private fun deleteWordShared(wordId: String) {
        val list = getWordsList().toMutableList()
        list.remove(wordId)
        saveWordsList(list)
    }

    private fun saveWordsList(list: List<String>) {
        storage[KEY_WORDS] = Adapters.saved.toJson(list)
    }

    companion object {
        private val KEY_WORDS = stringPreferencesKey("WORDS")
        private const val FREE_WORDS = 5
    }
}
