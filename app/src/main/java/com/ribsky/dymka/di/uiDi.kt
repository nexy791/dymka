package com.ribsky.dymka.di

import com.ribsky.account.dialog.account.AccountViewModel
import com.ribsky.account.dialog.profile.ProfileViewModel
import com.ribsky.article.ui.ArticleViewModel
import com.ribsky.article.ui.fragments.base.BaseArticleViewModel
import com.ribsky.articles.dialogs.info.ArticleInfoViewModel
import com.ribsky.articles.ui.ArticlesViewModel
import com.ribsky.auth.save.SaveProgressViewModel
import com.ribsky.auth.ui.AuthViewModel
import com.ribsky.dymka.ui.MainViewModel
import com.ribsky.feed.ui.FeedViewModel
import com.ribsky.game.ui.game.GameViewModel
import com.ribsky.games.ui.games.GamesViewModel
import com.ribsky.intro.ui.IntroViewModel
import com.ribsky.intro.ui.fragments.BaseViewModel
import com.ribsky.intro.ui.fragments.from.IntroFromViewModel
import com.ribsky.intro.ui.fragments.goal.IntroGoalViewModel
import com.ribsky.intro.ui.fragments.level.IntroLevelViewModel
import com.ribsky.intro.ui.fragments.notifications.IntroNotificationsViewModel
import com.ribsky.lesson.ui.LessonViewModel
import com.ribsky.lesson.utils.checker.factory.CheckerFactory
import com.ribsky.lesson.utils.checker.factory.CheckerFactoryImpl
import com.ribsky.lessons.dialogs.info.LessonInfoViewModel
import com.ribsky.lessons.ui.LessonsViewModel
import com.ribsky.lessons.ui.sheets.SheetsViewModel
import com.ribsky.loader.ui.LoaderViewModel
import com.ribsky.notes.ui.NotesViewModel
import com.ribsky.notes.ui.all.MyNotesViewModel
import com.ribsky.paywall.dialogs.paywall.PayWallViewModel
import com.ribsky.settings.ui.blocked.BlockedUsersViewModel
import com.ribsky.settings.ui.delete.DeleteAccountViewModel
import com.ribsky.settings.ui.settings.SettingsViewModel
import com.ribsky.share.ui.calendar.StreakCalendarViewModel
import com.ribsky.share.ui.share.ShareStreakViewModel
import com.ribsky.share.ui.word.ShareWordViewModel
import com.ribsky.shop.ui.ShopViewModel
import com.ribsky.test.ui.TestDetailsViewModel
import com.ribsky.test.ui.blitz.BlitzViewModel
import com.ribsky.test.ui.blitz.settings.BlitzSettingsViewModel
import com.ribsky.test.ui.favorites.FavoritesViewModel
import com.ribsky.test.ui.stress.StressListViewModel
import com.ribsky.test.ui.stress.StressViewModel
import com.ribsky.tests.dialogs.info.TestInfoViewModel
import com.ribsky.tests.ui.TestsViewModel
import com.ribsky.top.ui.blitz.TopBlitzViewModel
import com.ribsky.top.ui.stars.TopStarsViewModel
import com.ribsky.top.ui.streak.TopStreakViewModel
import com.ribsky.top.ui.tests.TopTestsViewModel
import com.ribsky.top.ui.top.TopViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val uiDi = module {

    viewModel {
        MainViewModel(
            getUserUseCase = get(),
            subManager = get(),
            getRateDialogStatusUseCase = get(),
            getDiscountUseCase = get(),
            isNeedToFillBioUseCase = get(),
            topInteractor = get(),
            streakFreezeInteractor = get(),
            awardInteractor = get(),
            notificationInteractor = get(),
            nextLessonInteractor = get(),
            newsTargetInteractor = get()
        )
    }

    viewModel {
        AuthViewModel(
            authUseCase = get(),
            authGuestUseCase = get(),
            clearDataUseCase = get()
        )
    }

    viewModel {
        AccountViewModel(
            getUserUseCase = get(),
            lessonInteractor = get(),
            getStreakUseCase = get(),
            getLevelByIdUseCase = get(),
            getGoalByIdUseCase = get(),
            isTodayStreakUseCase = get(),
            stressInteractor = get(),
            awardInteractor = get(),
            subManager = get(),
            getDiscountUseCase = get(),
        )
    }

    viewModel {
        FeedViewModel(
            getBestWordUseCase = get(),
            subManager = get(),
            paragraphInteractor = get(),
            isTodayStreakUseCase = get(),
            getCurrentStreakUseCase = get(),
            streakFreezeInteractor = get(),
            getDiscountUseCase = get(),
            getPromoUseCase = get(),
            nextLessonInteractor = get(),
            isGuestUseCase = get(),
            lessonInteractor = get(),
            getAllNotesUseCase = get()
        )
    }

    viewModel {
        LessonViewModel(
            getLessonContentUseCase = get(),
            getUserUseCase = get(),
            lessonInteractor = get(),
            lessonProgressInteractor = get(),
            freeHelpRepository = get(),
            chatMapperFactory = get(),
            checkerFactory = get(),
            mistakesInteractor = get(),
            subManager = get(),
            addNoteUseCase = get(),
            getDiscountUseCase = get()
        )
    }

    factory<CheckerFactory> {
        CheckerFactoryImpl()
    }

    viewModel {
        LessonsViewModel(
            subManager = get(),
            addActiveLessonUseCase = get(),
            isContentExistsUseCase = get(),
            lessonInteractor = get(),
            paragraphInteractor = get(),
            setTodayStreakUseCase = get(),
            isTodayStreakUseCase = get(),
            getCurrentStreakUseCase = get(),
            getDiscountUseCase = get(),
            addStarsToLessonUseCase = get(),
            topInteractor = get(),
            nextLessonInteractor = get(),
            streakReminderInteractor = get(),
            freeLessonInteractor = get(),
            offlineTopicInteractor = get()
        )
    }

    viewModel {
        TopViewModel(
            moderationInteractor = get(),
        )
    }

    viewModel {
        TopTestsViewModel(
            getUserUseCase = get(),
            getLastTimeUseCase = get(),
            topInteractor = get()
        )
    }

    viewModel {
        TopStarsViewModel(
            getUserUseCase = get(),
            getLastTimeUseCase = get(),
            topInteractor = get()
        )
    }

    viewModel {
        TopBlitzViewModel(
            getUserUseCase = get(),
            getLastTimeUseCase = get(),
            topInteractor = get()
        )
    }

    viewModel {
        ShopViewModel(
            subManager = get(),
            getDiscountUseCase = get(),
            getUserUseCase = get(),
            topInteractor = get()
        )
    }

    viewModel {
        LoaderViewModel(
            loadDataUseCase = get(),
            syncUserUseCase = get(),
            getUserUseCase = get(),
            signOutUseCase = get(),
        )
    }

    viewModel {
        SettingsViewModel(
            signOutUseCase = get(),
            isGuestUseCase = get(),
            openReviewAccessUseCase = get(),
            notificationInteractor = get(),
            subManager = get(),
            getDiscountUseCase = get(),
        )
    }

    viewModel {
        SaveProgressViewModel(
            saveGuestUseCase = get(),
        )
    }

    viewModel {
        BlockedUsersViewModel(
            moderationInteractor = get(),
        )
    }

    viewModel {
        DeleteAccountViewModel(
            deleteAccountUseCase = get(),
            isGuestUseCase = get(),
            subManager = get(),
        )
    }

    viewModel {
        GamesViewModel(
            subManager = get(),
            isContentExistsUseCase = get(),
            testInteractor = get(),
            getDiscountUseCase = get()
        )
    }

    viewModel {
        GameViewModel(
            getUserUseCase = get(),
            getTestContentUseCase = get(),
            testInteractor = get()
        )
    }

    viewModel {
        LessonInfoViewModel(
            lessonInteractor = get()
        )
    }

    viewModel {
        ProfileViewModel(
            topInteractor = get(),
            lessonInteractor = get(),
            getLevelByIdUseCase = get(),
            getGoalByIdUseCase = get(),
            moderationInteractor = get(),
            stressInteractor = get(),
            subManager = get(),
            getDiscountUseCase = get(),
        )
    }

    viewModel {
        TestInfoViewModel(
            testInteractor = get(),
            testProgressInteractor = get(),
            subManager = get()
        )
    }

    viewModel {
        TestsViewModel(
            subManager = get(),
            isContentExistsUseCase = get(),
            testInteractor = get(),
            isTodayStreakUseCase = get(),
            getCurrentStreakUseCase = get(),
            getDiscountUseCase = get(),
            topInteractor = get(),
            getTestScoreUseCase = get(),
            blitzInteractor = get(),
            stressInteractor = get(),
            streakReminderInteractor = get(),
            saveWordInteractor = get(),
            testProgressInteractor = get(),
            storeReviewInteractor = get(),
            offlineTopicInteractor = get()
        )
    }

    viewModel {
        BlitzSettingsViewModel(
            testInteractor = get(),
            blitzInteractor = get(),
            subManager = get(),
            getDiscountUseCase = get()
        )
    }

    viewModel {
        BlitzViewModel(
            testInteractor = get(),
            getTestContentUseCase = get(),
            addTestScoreUseCase = get(),
            blitzInteractor = get(),
            subManager = get(),
            getDiscountUseCase = get(),
            saveWordInteractor = get(),
            topInteractor = get()
        )
    }

    viewModel {
        StressListViewModel(
            stressInteractor = get(),
            subManager = get()
        )
    }

    viewModel {
        StressViewModel(
            stressInteractor = get(),
            addTestScoreUseCase = get(),
            saveWordInteractor = get(),
            subManager = get(),
            getDiscountUseCase = get()
        )
    }

    viewModel {
        FavoritesViewModel(
            saveWordInteractor = get(),
            stressInteractor = get(),
            getTestContentUseCase = get(),
            testInteractor = get()
        )
    }

    viewModel {
        TestDetailsViewModel(
            getTestContentUseCase = get(),
            getUserUseCase = get(),
            testInteractor = get(),
            subManager = get(),
            addTestScoreUseCase = get(),
            saveWordInteractor = get(),
            mistakesInteractor = get(),
            getDiscountUseCase = get(),
            testProgressInteractor = get(),
            explainMistakeUseCase = get(),
            getBotLimitUseCase = get(),
            moderationInteractor = get()
        )
    }

    viewModel {
        ShareWordViewModel(
            bestWordUseCase = get()
        )
    }

    viewModel {
        BaseViewModel()
    }

    viewModel {
        IntroViewModel(
            getCurrentFromBioUseCase = get(),
            getCurrentGoalBioUseCase = get(),
            getCurrentLevelBioUseCase = get(),
            skipBioUseCase = get(),
        )
    }

    viewModel {
        TopStreakViewModel(
            getUserUseCase = get(),
            getLastTimeUseCase = get(),
            topInteractor = get()
        )
    }

    viewModel {
        ShareStreakViewModel(
            streakFreezeInteractor = get(),
            getTodayAnswersUseCase = get(),
            notificationInteractor = get()
        )
    }

    viewModel {
        StreakCalendarViewModel(
            subManager = get(),
            getDiscountUseCase = get(),
            streakFreezeInteractor = get()
        )
    }

    viewModel {
        IntroGoalViewModel(
            setGoalBioUseCase = get(),
            getGoalsBioUseCase = get()
        )
    }

    viewModel {
        IntroLevelViewModel(
            setLevelBioUseCase = get(),
            getLevelsBioUseCase = get()
        )
    }

    viewModel {
        IntroNotificationsViewModel(
            streakReminderInteractor = get()
        )
    }

    viewModel {
        IntroFromViewModel(
            setFromBioUseCase = get(),
            getFromsBioUseCase = get()
        )
    }

    viewModel {
        MyNotesViewModel(
            getAllNotesUseCase = get(),
            paragraphInteractor = get()
        )
    }

    viewModel {
        NotesViewModel(
            getNotesUseCase = get(),
            deleteNoteUseCase = get(),
            subManager = get(),
            getDiscountUseCase = get()
        )
    }

    viewModel {
        PayWallViewModel(
            topInteractor = get()
        )
    }

    viewModel {
        ArticlesViewModel(
            subManager = get(),
            articleMarksInteractor = get(),
            getDiscountUseCase = get(),
            isContentExistsUseCase = get(),
            getArticlesUseCase = get()
        )
    }

    viewModel {
        ArticleViewModel(
            getArticleContentUseCase = get(),
            getArticleUseCase = get(),
            getArticlesUseCase = get(),
            articleMarksInteractor = get(),
            testInteractor = get(),
            testProgressInteractor = get(),
            saveWordInteractor = get(),
            isContentExistsUseCase = get(),
            getCurrentStreakUseCase = get(),
            subManager = get(),
            getDiscountUseCase = get()
        )
    }

    viewModel {
        SheetsViewModel(
            getArticlesUseCase = get(),
            isContentExistsUseCase = get()
        )
    }

    viewModel {
        ArticleInfoViewModel(
            getArticleUseCase = get()
        )
    }

    viewModel {
        BaseArticleViewModel()
    }
}
