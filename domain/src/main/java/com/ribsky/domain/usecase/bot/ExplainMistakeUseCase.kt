package com.ribsky.domain.usecase.bot

import com.ribsky.domain.model.test.WrongAnswer
import com.ribsky.domain.repository.BotRepository
import com.ribsky.domain.repository.ExplainRepository

/** The cat explains one mistake in a sentence or two. It takes one answer of the day, as a question in the chat. */
interface ExplainMistakeUseCase {
    suspend fun invoke(answer: WrongAnswer): Result<String>
}

class ExplainMistakeUseCaseImpl(
    private val botRepository: BotRepository,
    private val explainRepository: ExplainRepository,
) : ExplainMistakeUseCase {

    override suspend fun invoke(answer: WrongAnswer): Result<String> {
        if (!botRepository.canBotAnswer()) return Result.failure(ExplainRepository.LimitException())
        return explainRepository.explain(answer.toQuestion())
            .onSuccess { botRepository.incrementAnswers() }
            // The server has counted it too
            .onFailure { if (it is ExplainRepository.RefusedException) botRepository.incrementAnswers() }
    }

    private fun WrongAnswer.toQuestion() = """
        Поясни одним-двома реченнями, чому правильна саме ця відповідь і що не так із моєю.
        Завдання: $task
        Варіанти: ${options.joinToString("; ")}
        Моя відповідь: $picked
        Правильна відповідь: $correct
    """.trimIndent().take(MAX_LENGTH)

    private companion object {
        // The server does not take a longer task: functions/index.js
        const val MAX_LENGTH = 1500
    }
}
