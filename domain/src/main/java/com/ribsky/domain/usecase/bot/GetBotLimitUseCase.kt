package com.ribsky.domain.usecase.bot

import com.ribsky.domain.repository.BotRepository

interface GetBotLimitUseCase {
    fun invoke(): BotLimit
}

/**
 * How many times the cat answers.
 *
 * @param daily all the answers of a day, the used ones too
 */
data class BotLimit(val daily: Int, val left: Int)

class GetBotLimitUseCaseImpl(
    private val botRepository: BotRepository,
) : GetBotLimitUseCase {

    override fun invoke() = BotLimit(
        daily = botRepository.getDailyLimit(),
        left = botRepository.getAvailableAnswers()
    )
}
