package com.ribsky.domain.repository

interface BlitzRepository {

    fun getRecord(): Int

    fun setRecord(record: Int)
}
