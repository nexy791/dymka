package com.ribsky.domain.usecase.blitz

import com.ribsky.domain.model.blitz.BlitzSettings
import com.ribsky.domain.repository.BlitzRepository

interface BlitzInteractor {

    fun getRecord(): Int

    /** Returns true when the score is a new record. */
    fun saveScore(score: Int): Boolean

    fun getSettings(): BlitzSettings

    fun setSettings(settings: BlitzSettings)
}

class BlitzInteractorImpl(
    private val blitzRepository: BlitzRepository,
) : BlitzInteractor {

    override fun getRecord(): Int = blitzRepository.getRecord()

    override fun saveScore(score: Int): Boolean {
        if (!getSettings().isRecordCounted || score <= getRecord()) return false
        blitzRepository.setRecord(score)
        return true
    }

    override fun getSettings(): BlitzSettings = blitzRepository.getSettings()

    override fun setSettings(settings: BlitzSettings) = blitzRepository.setSettings(settings)
}
