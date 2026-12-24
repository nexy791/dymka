package com.ribsky.domain.usecase.blitz

import com.ribsky.domain.repository.BlitzRepository

interface BlitzInteractor {

    fun getRecord(): Int

    /** Returns true when the score is a new record. */
    fun saveScore(score: Int): Boolean
}

class BlitzInteractorImpl(
    private val blitzRepository: BlitzRepository,
) : BlitzInteractor {

    override fun getRecord(): Int = blitzRepository.getRecord()

    override fun saveScore(score: Int): Boolean {
        if (score <= getRecord()) return false
        blitzRepository.setRecord(score)
        return true
    }
}
