package com.ribsky.data.repository

import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.FirebaseFunctionsException
import com.ribsky.billing.manager.SubManager
import com.ribsky.common.utils.internet.InternetManager
import com.ribsky.domain.exceptions.Exceptions
import com.ribsky.domain.repository.ExplainRepository
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

class ExplainRepositoryImpl(
    private val functions: FirebaseFunctions,
    private val subManager: SubManager,
    private val internetManager: InternetManager,
) : ExplainRepository {

    // The same function as in the chat: functions/index.js. Without "answer" the text breaks the rules
    override suspend fun explain(question: String): Result<String> = try {
        // The library would wait for the whole timeout
        if (!internetManager.isOnline()) throw Exceptions.NoInternetException()
        val result = functions.getHttpsCallable("askCat")
            .withTimeout(TIMEOUT, TimeUnit.SECONDS)
            .call(mapOf("question" to question, "isLesson" to true, "isPremium" to subManager.isSub()))
            .await()
            .data as Map<*, *>
        Result.success(result["answer"] as? String ?: throw ExplainRepository.RefusedException())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        val isLimit = (e as? FirebaseFunctionsException)?.code == FirebaseFunctionsException.Code.RESOURCE_EXHAUSTED
        Result.failure(if (isLimit) ExplainRepository.LimitException() else e)
    }

    private companion object {
        // The next question is one tap away, nobody waits longer
        const val TIMEOUT = 30L
    }
}
