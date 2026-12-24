package com.ribsky.data.repository.test

import androidx.datastore.preferences.core.intPreferencesKey
import com.ribsky.core.storage.Storage
import com.ribsky.domain.model.test.TestAnswers
import com.ribsky.domain.repository.TestProgressRepository

class TestProgressRepositoryImpl(
    private val storage: Storage,
) : TestProgressRepository {

    override fun getAnswers(testId: String) = TestAnswers(
        correct = storage[correctKey(testId)] ?: 0,
        total = storage[totalKey(testId)] ?: 0
    )

    override fun setAnswers(testId: String, answers: TestAnswers) = storage.edit {
        it[correctKey(testId)] = answers.correct
        it[totalKey(testId)] = answers.total
    }

    private companion object {
        fun correctKey(testId: String) = intPreferencesKey("test_correct_$testId")
        fun totalKey(testId: String) = intPreferencesKey("test_total_$testId")
    }
}
