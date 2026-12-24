package com.ribsky.domain.repository

import com.ribsky.domain.model.test.TestAnswers

/** What the user has answered in every test. */
interface TestProgressRepository {

    fun getAnswers(testId: String): TestAnswers

    fun setAnswers(testId: String, answers: TestAnswers)
}
