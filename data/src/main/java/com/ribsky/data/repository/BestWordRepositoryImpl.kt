package com.ribsky.data.repository

import com.ribsky.common.utils.widget.WordWidgetManager
import com.ribsky.data.mapper.best.BestMapper
import com.ribsky.data.service.offline.best.BestWordDao
import com.ribsky.data.service.online.best.BestWordService
import com.ribsky.domain.model.best.BaseBestWordModel
import com.ribsky.domain.repository.BestWordRepository
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlin.random.Random

class BestWordRepositoryImpl(
    private val bestWordService: BestWordService,
    private val mapper: BestMapper,
    private val bestWordDao: BestWordDao,
    private val wordWidgetManager: WordWidgetManager,
) : BestWordRepository {

    override suspend fun loadWords(): Result<List<BaseBestWordModel>> {
        val result = bestWordService.loadWords()
        result.onSuccess {
            bestWordDao._insert(it)
            wordWidgetManager.update()
        }
        return result.mapCatching { list -> list.map { mapper.map(it) } }
    }

    override suspend fun getWord(): BaseBestWordModel {
        val word = bestWordService.getCurrentBestWord()
        return mapper.map(word)
    }

    // The order is mixed once and stays, so a word comes back only when all the others have been shown.
    // The file gives no ids and every loading makes new ones, only the word itself does not change
    override suspend fun getDayWord(): BaseBestWordModel? {
        val words = bestWordDao.get().associateBy { it.title }.toSortedMap().values.toList()
        if (words.isEmpty()) return null
        val now = System.currentTimeMillis()
        val day = TimeUnit.MILLISECONDS.toDays(now + TimeZone.getDefault().getOffset(now))
        return mapper.map(words.shuffled(Random(DAY_SEED))[(day % words.size).toInt()])
    }

    override suspend fun getWordById(id: Int): BaseBestWordModel {
        val word = bestWordDao.get(id)
        return mapper.map(word!!)
    }

    override suspend fun isNotEmpty(): Boolean = bestWordDao.getOneWord().isNotEmpty()

    private companion object {
        const val DAY_SEED = 1
    }
}
