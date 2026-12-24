package com.ribsky.domain.repository

import com.ribsky.domain.model.stress.StressWordModel

interface StressRepository {

    fun getWords(): List<StressWordModel>

    fun getLearnedWords(): Set<String>

    fun setLearnedWords(words: Set<String>)
}
