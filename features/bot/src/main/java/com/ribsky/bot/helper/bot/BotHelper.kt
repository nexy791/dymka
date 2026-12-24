package com.ribsky.bot.helper.bot

interface BotHelper {

    fun init(token: String)

    fun getAnswer(
        question: String,
        callback: (answer: String) -> Unit,
        errorCallback: (error: String, ignoreError: Boolean) -> Unit,
    )
}
