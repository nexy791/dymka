package com.ribsky.domain.repository

import com.ribsky.domain.model.blitz.BlitzSettings

interface BlitzRepository {

    fun getRecord(): Int

    fun setRecord(record: Int)

    fun getSettings(): BlitzSettings

    fun setSettings(settings: BlitzSettings)
}
