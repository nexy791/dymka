package com.ribsky.data.service.online.best

import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import com.google.firebase.firestore.FirebaseFirestore
import com.ribsky.core.storage.Storage
import com.ribsky.data.model.BestWordApiModel
import com.ribsky.data.service.file.FileService
import com.ribsky.data.service.file.readContent
import com.ribsky.data.service.offline.best.BestWordDao
import com.ribsky.data.utils.moshi.Adapters
import kotlinx.coroutines.tasks.await
import java.util.*

class BestWordServiceImpl(
    private val db: FirebaseFirestore,
    private val fileService: FileService,
    private val storage: Storage,
    private val bestWordDao: BestWordDao,
) : BestWordService {

    override suspend fun loadWords(): Result<List<BestWordApiModel>> {
        val wordsResult = runCatching {
            val request = db.collection("words")
                .document("words")
                .get()
                .await()

            val link = request.data!!["link"]!!.toString()
            fileService.readContent(link, Adapters.bestWords).getOrThrow()
        }
        return wordsResult
    }

    override suspend fun getCurrentBestWord(): BestWordApiModel {
        val id = getSavedWordId()
        if (!isCurrentWordNeedUpdate() && id != null) bestWordDao.get(id)?.let { return it }
        saveWordId(bestWordDao.get().shuffled().first().id)
        return getCurrentBestWord()
    }

    private fun saveWordId(id: Int) {
        storage[WORD] = id
    }

    private fun getSavedWordId(): Int? = storage[WORD]

    private fun isCurrentWordNeedUpdate(): Boolean {
        val lastUpdate = storage[WORD_LAST_UPDATE] ?: 0
        val currentTime = Date().time
        val isNeedUpdate = currentTime - lastUpdate > 3600000
        if (isNeedUpdate) {
            storage[WORD_LAST_UPDATE] = currentTime
        }
        return isNeedUpdate
    }

    companion object {
        private val WORD_LAST_UPDATE = longPreferencesKey("word_last_update")
        private val WORD = intPreferencesKey("word")
    }
}
