package com.ribsky.dymka.di

import com.ribsky.common.utils.internet.InternetManager
import com.ribsky.common.utils.internet.InternetManagerImpl
import com.ribsky.common.utils.news.NewsManager
import com.ribsky.common.utils.reminder.StreakReminderManager
import com.ribsky.common.utils.widget.StreakWidgetManager
import com.ribsky.common.utils.widget.WordWidgetManager
import com.ribsky.dymka.news.NewsManagerImpl
import com.ribsky.dymka.reminder.StreakReminderManagerImpl
import com.ribsky.share.widget.StreakWidgetManagerImpl
import com.ribsky.share.widget.WordWidgetManagerImpl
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

    factory<WordWidgetManager> {
        WordWidgetManagerImpl(
            context = get()
        )
    }

    factory<NewsManager> {
        NewsManagerImpl(
            context = get()
        )
    }

    factory<StreakReminderManager> {
        StreakReminderManagerImpl(
            context = get()
        )
    }
}
