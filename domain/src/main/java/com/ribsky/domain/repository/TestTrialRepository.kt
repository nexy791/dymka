package com.ribsky.domain.repository

/** The closed test that the person tries for free. It is chosen once and stays chosen after a sign-out. */
interface TestTrialRepository {

    /** Null until a test is chosen. */
    fun getTest(): String?

    /** The free questions of the chosen test that are already answered. */
    fun getUsedCount(): Int

    fun setTest(id: String, usedCount: Int)
}
