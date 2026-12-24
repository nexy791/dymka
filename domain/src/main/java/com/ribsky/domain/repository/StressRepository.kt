package com.ribsky.domain.repository

import com.ribsky.domain.model.stress.StressSet
import com.ribsky.domain.model.stress.StressWordModel

interface StressRepository {

    /** The file with the words on the server. */
    val content: String

    /** The words of all the lists. */
    suspend fun getWords(): Result<List<StressWordModel>>

    fun getLearnedWords(): Set<String>

    fun setLearnedWords(words: Set<String>)

    /** The lists that the user has chosen, null before the first choice. */
    fun getSets(): Set<StressSet>?

    fun setSets(sets: Set<StressSet>)
}
