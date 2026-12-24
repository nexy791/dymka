package com.ribsky.dymka.di

import com.ribsky.common.utils.internet.InternetManager
import com.ribsky.common.utils.internet.InternetManagerImpl
import com.ribsky.common.utils.reminder.StreakReminderManager
import com.ribsky.common.utils.widget.StreakWidgetManager
import com.ribsky.dymka.reminder.StreakReminderManagerImpl
import com.ribsky.share.widget.StreakWidgetManagerImpl
import org.koin.dsl.module

val commonDi = module {

    factory<InternetManager> {
        InternetManagerImpl(
            context = get()
        )
    }

    factory<StreakWidgetManager> {
        StreakWidgetManagerImpl(
            context = get()
        )
    }

    factory<StreakReminderManager> {
        StreakReminderManagerImpl(
            context = get()
        )
    }
}
