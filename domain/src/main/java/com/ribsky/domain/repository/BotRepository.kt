package com.ribsky.domain.repository

interface BotRepository {
    fun getTotalAnswers(): Int
    fun getAvailableAnswers(): Int
    fun incrementAnswers()
    fun setDefaultTotalAnswers(defaultTotalAnswers: Int)
    fun canBotAnswer(): Boolean
}
