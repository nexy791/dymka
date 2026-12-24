package com.ribsky.domain.repository

interface BotRepository {
    fun getTotalAnswers(): Int
    fun getAvailableAnswers(): Int

    /** All the answers of today, the used ones too. */
    fun getDailyLimit(): Int
    fun incrementAnswers()
    fun setDefaultTotalAnswers(defaultTotalAnswers: Int)
    fun canBotAnswer(): Boolean
}
