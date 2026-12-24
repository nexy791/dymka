package com.ribsky.bot.di

import com.ribsky.bot.helper.bot.BotHelperImpl
import com.ribsky.bot.ui.BotViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val botDi = module {
    viewModel {
        BotViewModel(
            savedState = get(),
            getUserUseCase = get(),
            botHelper = BotHelperImpl(functions = get(), subManager = get()),
            subManager = get(),
            addBotScoreUseCase = get(),
            canBotReplyUseCase = get(),
            getBotScoreForTodayUseCase = get(),
            getBotLimitUseCase = get(),
            mistakesInteractor = get(),
            addNoteUseCase = get(),
            getDiscountUseCase = get(),
            moderationInteractor = get(),
        )
    }
}
