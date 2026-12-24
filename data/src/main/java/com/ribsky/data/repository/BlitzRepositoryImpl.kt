package com.ribsky.data.repository

import android.content.SharedPreferences
import androidx.core.content.edit
import com.ribsky.domain.repository.BlitzRepository

class BlitzRepositoryImpl(
    private val sharedPreferences: SharedPreferences,
) : BlitzRepository {

    override fun getRecord(): Int = sharedPreferences.getInt(PREF_RECORD, 0)

    override fun setRecord(record: Int) {
        sharedPreferences.edit { putInt(PREF_RECORD, record) }
    }

    private companion object {
        const val PREF_RECORD = "blitz_record"
    }
}
