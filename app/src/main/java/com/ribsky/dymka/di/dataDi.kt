package com.ribsky.dymka.di

import com.ribsky.core.storage.Storage
import com.ribsky.data.repository.ActiveRepositoryImpl
import com.ribsky.data.repository.ArticleMarksRepositoryImpl
import com.ribsky.data.repository.ArticleRepositoryImpl
import com.ribsky.data.repository.AwardRepositoryImpl
import com.ribsky.data.repository.BestWordRepositoryImpl
import com.ribsky.data.repository.BioRepositoryImpl
import com.ribsky.data.repository.BlitzRepositoryImpl
import com.ribsky.data.repository.BotRepositoryImpl
import com.ribsky.data.repository.ClearRepositoryImpl
import com.ribsky.data.repository.ConfigRepositoryImpl
import com.ribsky.data.repository.DataRepositoryImpl
import com.ribsky.data.repository.ExplainRepositoryImpl
import com.ribsky.data.repository.FileRepositoryImpl
import com.ribsky.data.repository.FreeHelpRepositoryImpl
import com.ribsky.data.repository.FreeLessonRepositoryImpl
import com.ribsky.data.repository.LessonProgressRepositoryImpl
import com.ribsky.data.repository.LessonRepositoryImpl
import com.ribsky.data.repository.MistakesRepositoryImpl
import com.ribsky.data.repository.ModerationRepositoryImpl
import com.ribsky.data.repository.NotificationRepositoryImpl
import com.ribsky.data.repository.NotesRepositoryImpl
import com.ribsky.data.repository.OfflineRepositoryImpl
import com.ribsky.data.repository.ParagraphRepositoryImpl
import com.ribsky.data.repository.SaveRepositoryImpl
import com.ribsky.data.repository.SettingsRepositoryImpl
import com.ribsky.data.repository.StoreReviewRepositoryImpl
import com.ribsky.data.repository.StreakRepositoryImpl
import com.ribsky.data.repository.TextSizeRepositoryImpl
import com.ribsky.data.repository.TopRepositoryImpl
import com.ribsky.data.repository.UserRepositoryImpl
import com.ribsky.data.repository.auth.AuthRepositoryImpl
import com.ribsky.data.repository.stress.StressRepositoryImpl
import com.ribsky.data.repository.test.TestProgressRepositoryImpl
import com.ribsky.data.repository.test.TestRepositoryImpl
import com.ribsky.data.repository.test.TestTrialRepositoryImpl
import com.ribsky.data.service.config.ConfigService
import com.ribsky.data.service.config.ConfigServiceImpl
import com.ribsky.data.service.news.NewsService
import com.ribsky.data.service.news.NewsServiceImpl
import com.ribsky.data.service.file.FileService
import com.ribsky.data.service.file.FileServiceImpl
import com.ribsky.data.service.offline.time.TimeService
import com.ribsky.data.service.offline.time.TimeServiceImpl
import com.ribsky.data.service.online.article.ArticleService
import com.ribsky.data.service.online.article.ArticleServiceImpl
import com.ribsky.data.service.online.best.BestWordService
import com.ribsky.data.service.online.best.BestWordServiceImpl
import com.ribsky.data.service.online.lesson.LessonService
import com.ribsky.data.service.online.lesson.LessonServiceImpl
import com.ribsky.data.service.online.paragraph.ParagraphService
import com.ribsky.data.service.online.paragraph.ParagraphServiceImpl
import com.ribsky.data.service.online.test.TestService
import com.ribsky.data.service.online.test.TestServiceImpl
import com.ribsky.data.service.online.top.TopService
import com.ribsky.data.service.online.top.TopServiceImpl
import com.ribsky.data.service.user.UserService
import com.ribsky.data.service.user.UserServiceImpl
import com.ribsky.domain.repository.ActiveRepository
import com.ribsky.domain.repository.ArticleMarksRepository
import com.ribsky.domain.repository.ArticleRepository
import com.ribsky.domain.repository.AuthRepository
import com.ribsky.domain.repository.AwardRepository
import com.ribsky.domain.repository.BestWordRepository
import com.ribsky.domain.repository.BioRepository
import com.ribsky.domain.repository.BlitzRepository
import com.ribsky.domain.repository.BotRepository
import com.ribsky.domain.repository.ClearRepository
import com.ribsky.domain.repository.ConfigRepository
import com.ribsky.domain.repository.DataRepository
import com.ribsky.domain.repository.ExplainRepository
import com.ribsky.domain.repository.FileRepository
import com.ribsky.domain.repository.FreeHelpRepository
import com.ribsky.domain.repository.FreeLessonRepository
import com.ribsky.domain.repository.LessonProgressRepository
import com.ribsky.domain.repository.LessonRepository
import com.ribsky.domain.repository.MistakesRepository
import com.ribsky.domain.repository.ModerationRepository
import com.ribsky.domain.repository.NotificationRepository
import com.ribsky.domain.repository.NotesRepository
import com.ribsky.domain.repository.OfflineRepository
import com.ribsky.domain.repository.ParagraphRepository
import com.ribsky.domain.repository.SaveRepository
import com.ribsky.domain.repository.SettingsRepository
import com.ribsky.domain.repository.StoreReviewRepository
import com.ribsky.domain.repository.StreakRepository
import com.ribsky.domain.repository.StressRepository
import com.ribsky.domain.repository.TestProgressRepository
import com.ribsky.domain.repository.TestRepository
import com.ribsky.domain.repository.TestTrialRepository
import com.ribsky.domain.repository.TextSizeRepository
import com.ribsky.domain.repository.TopRepository
import com.ribsky.domain.repository.UserRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

// TODO: data layer need to be refactored
val dataDi = module {

    single<UserRepository> {
        UserRepositoryImpl(
            userService = get()
        )
    }

    single<UserService> {
        UserServiceImpl(
            database = get(),
            auth = get(),
            storage = get(),
            activeRepository = get(),
            saveRepository = get(),
            subManager = get(),
            internetManager = get(),
            botRepository = get(),
            streakRepository = get(),
            bioRepository = get(),
            blitzRepository = get(),
            stressRepository = get(),
            awardRepository = get(),
        )
    }

    single<AuthRepository> {
        AuthRepositoryImpl(
            auth = get(),
            userService = get(),
            functions = get(),
        )
    }

    single<LessonRepository> {
        LessonRepositoryImpl(
            lessonService = get(),
            fileService = get(),
            lessonsDao = get(),
            mapper = get()
        )
    }

    single<LessonProgressRepository> {
        LessonProgressRepositoryImpl(
            storage = get()
        )
    }

    single<FreeLessonRepository> {
        FreeLessonRepositoryImpl(
            phoneStorage = Storage.of(androidContext(), "phone")
        )
    }

    single<OfflineRepository> {
        OfflineRepositoryImpl(
            context = get(),
            firebaseStorage = get(),
            fileService = get(),
            lessonRepository = get(),
            storage = get()
        )
    }

    factory<LessonService> {
        LessonServiceImpl(
            db = get()
        )
    }

    single<ParagraphRepository> {
        ParagraphRepositoryImpl(
            dao = get(),
            paragraphService = get(),
            mapper = get(),
        )
    }

    factory<ParagraphService> {
        ParagraphServiceImpl(
            db = get()
        )
    }

    single<BestWordRepository> {
        BestWordRepositoryImpl(
            bestWordDao = get(),
            bestWordService = get(),
            mapper = get(),
            wordWidgetManager = get()
        )
    }

    factory<BestWordService> {
        BestWordServiceImpl(
            db = get(),
            fileService = get(),
            storage = get(),
            bestWordDao = get()
        )
    }

    single<TestRepository> {
        TestRepositoryImpl(
            testsDao = get(),
            fileService = get(),
            testService = get(),
            mapper = get()
        )
    }

    factory<TestService> {
        TestServiceImpl(
            db = get()
        )
    }

    single<TopRepository> {
        TopRepositoryImpl(
            topDao = get(),
            topService = get(),
            topMapper = get(),
            userService = get(),
            moderationRepository = get(),
            authRepository = get(),
            storage = get(),
        )
    }

    factory<TopService> {
        TopServiceImpl(
            db = get(),
            functions = get()
        )
    }

    single<FileRepository> {
        FileRepositoryImpl(
            fileService = get()
        )
    }

    single<FileService> {
        FileServiceImpl(
            context = get(),
            storage = get(),
            internetManager = get()
        )
    }

    single<DataRepository> {
        DataRepositoryImpl(
            lessonsRepository = get(),
            testRepository = get(),
            paragraphRepository = get(),
            bestWordRepository = get(),
            topRepository = get(),
            articleRepository = get(),
            internetManager = get(),
            timeService = get()
        )
    }

    single<ClearRepository> {
        ClearRepositoryImpl(
            firebaseAuth = get(),
            storage = get(),
            fileService = get(),
            bestWordDao = get(),
            lessonsDao = get(),
            testsDao = get(),
            paragraphDao = get(),
            activeLessonDao = get(),
            articlesDao = get(),
            starsLessonDao = get(),
            topRepository = get(),
            streakWidgetManager = get(),
            wordWidgetManager = get(),
            streakReminderManager = get(),
            subManager = get(),
        )
    }

    single<ModerationRepository> {
        ModerationRepositoryImpl(
            database = get(),
            auth = get(),
            blockedStorage = Storage.of(androidContext(), "blocked_users"),
        )
    }

    factory<NewsService> {
        NewsServiceImpl(
            messaging = get()
        )
    }

    single<NotificationRepository> {
        NotificationRepositoryImpl(
            notificationStorage = Storage.of(androidContext(), "notifications"),
            streakReminderManager = get(),
            newsManager = get(),
            newsService = get(),
        )
    }

    factory<SettingsRepository> {
        SettingsRepositoryImpl(
            storage = get(),
            timeService = get()
        )
    }

    single<FreeHelpRepository> {
        FreeHelpRepositoryImpl(
            phoneStorage = Storage.of(androidContext(), "phone")
        )
    }

    single<TextSizeRepository> {
        TextSizeRepositoryImpl(
            phoneStorage = Storage.of(androidContext(), "phone")
        )
    }

    single<ActiveRepository> {
        ActiveRepositoryImpl(
            storage = get(),
            activeLessonDao = get(),
            starsLessonDao = get()
        )
    }

    single<SaveRepository> {
        SaveRepositoryImpl(
            storage = get(),
            subManager = get(),
        )
    }

    single<TimeService> {
        TimeServiceImpl(
            storage = get(),
        )
    }

    single<ArticleMarksRepository> {
        ArticleMarksRepositoryImpl(
            storage = get()
        )
    }

    single<MistakesRepository> {
        MistakesRepositoryImpl(
            storage = get()
        )
    }

    single<BotRepository> {
        BotRepositoryImpl(
            storage = get(),
            subManager = get()
        )
    }

    single<ConfigRepository> {
        ConfigRepositoryImpl(
            configService = get(),
            promoMapper = get(),
            subManager = get()
        )
    }

    single<ConfigService> {
        ConfigServiceImpl(
            remoteConfig = get(),
            subManager = get()
        )
    }

    single<StreakRepository> {
        StreakRepositoryImpl(
            storage = get(),
            streakWidgetManager = get(),
            streakReminderManager = get(),
            subManager = get()
        )
    }

    single<BlitzRepository> {
        BlitzRepositoryImpl(
            storage = get()
        )
    }

    single<StressRepository> {
        StressRepositoryImpl(
            storage = get(),
            fileService = get()
        )
    }

    single<ExplainRepository> {
        ExplainRepositoryImpl(
            functions = get(),
            subManager = get(),
            internetManager = get()
        )
    }

    single<TestProgressRepository> {
        TestProgressRepositoryImpl(
            storage = get()
        )
    }

    single<AwardRepository> {
        AwardRepositoryImpl(
            storage = get()
        )
    }

    single<TestTrialRepository> {
        TestTrialRepositoryImpl(
            phoneStorage = Storage.of(androidContext(), "phone")
        )
    }

    single<StoreReviewRepository> {
        StoreReviewRepositoryImpl(
            phoneStorage = Storage.of(androidContext(), "phone")
        )
    }

    single<BioRepository> {
        BioRepositoryImpl(
            storage = get(),
            goalMapper = get(),
            levelMapper = get(),
            fromMapper = get()
        )
    }

    single<NotesRepository> {
        NotesRepositoryImpl(
            notesDao = get(),
            noteMapper = get(),
            subManager = get(),
            authRepository = get()
        )
    }

    single<ArticleRepository> {
        ArticleRepositoryImpl(
            articleService = get(),
            fileService = get(),
            articlesDao = get(),
            mapper = get()
        )
    }

    single<ArticleService> {
        ArticleServiceImpl(
            db = get()
        )
    }

}
