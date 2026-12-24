package com.ribsky.data.repository

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.ribsky.core.storage.Storage
import com.ribsky.domain.repository.ArticleMarksRepository

class ArticleMarksRepositoryImpl(
    private val storage: Storage,
) : ArticleMarksRepository {

    override fun getRead(): Set<String> = read(KEY_READ_ARTICLES)

    override fun setRead(id: String) {
        storage[KEY_READ_ARTICLES] = getRead() + id
    }

    override fun getSaved(): Set<String> = read(KEY_SAVED_ARTICLES)

    override fun setSaved(id: String, isSaved: Boolean) {
        storage[KEY_SAVED_ARTICLES] = if (isSaved) getSaved() + id else getSaved() - id
    }

    private fun read(key: Preferences.Key<Set<String>>): Set<String> = storage[key].orEmpty()

    companion object {
        val KEY_READ_ARTICLES = stringSetPreferencesKey("read_articles")
        val KEY_SAVED_ARTICLES = stringSetPreferencesKey("saved_articles")
    }
}
