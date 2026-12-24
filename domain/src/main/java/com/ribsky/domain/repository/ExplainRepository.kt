package com.ribsky.domain.repository

interface ExplainRepository {

    /**
     * The words of the cat about the mistake. The failure is [LimitException] when the answers of the day are over
     * and [RefusedException] when the cat does not speak about this text.
     */
    suspend fun explain(question: String): Result<String>

    class LimitException : Exception()

    /** Another try gives the same, but takes one more answer of the day. */
    class RefusedException : Exception()
}
