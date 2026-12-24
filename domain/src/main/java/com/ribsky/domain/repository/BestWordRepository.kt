package com.ribsky.domain.repository

import com.ribsky.domain.model.best.BaseBestWordModel

interface BestWordRepository {

    suspend fun loadWords(): Result<List<BaseBestWordModel>>

    suspend fun getWord(): BaseBestWordModel

    /** The same word from midnight to midnight. Null before the first loading and after a sign-out. */
    suspend fun getDayWord(): BaseBestWordModel?

    suspend fun getWordById(id: Int): BaseBestWordModel
    suspend fun isNotEmpty(): Boolean
}
