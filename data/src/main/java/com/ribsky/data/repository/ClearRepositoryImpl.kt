package com.ribsky.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.ribsky.billing.manager.SubManager
import com.ribsky.common.utils.reminder.StreakReminderManager
import com.ribsky.common.utils.widget.StreakWidgetManager
import com.ribsky.common.utils.widget.WordWidgetManager
import com.ribsky.core.storage.Storage
import com.ribsky.data.service.file.FileService
import com.ribsky.data.service.offline.active.ActiveLessonDao
import com.ribsky.data.service.offline.article.ArticlesDao
import com.ribsky.data.service.offline.best.BestWordDao
import com.ribsky.data.service.offline.lesson.LessonsDao
import com.ribsky.data.service.offline.paragraph.ParagraphDao
import com.ribsky.data.service.offline.stars.StarsLessonDao
import com.ribsky.data.service.offline.tests.TestsDao
import com.ribsky.domain.repository.ClearRepository
import com.ribsky.domain.repository.TopRepository

class ClearRepositoryImpl(
    private val firebaseAuth: FirebaseAuth,
    private val storage: Storage,
    private val fileService: FileService,
    private val bestWordDao: BestWordDao,
    private val lessonsDao: LessonsDao,
    private val testsDao: TestsDao,
    private val paragraphDao: ParagraphDao,
    private val activeLessonDao: ActiveLessonDao,
    private val articlesDao: ArticlesDao,
    private val starsLessonDao: StarsLessonDao,
    private val topRepository: TopRepository,
    private val streakWidgetManager: StreakWidgetManager,
    private val wordWidgetManager: WordWidgetManager,
    private val streakReminderManager: StreakReminderManager,
    private val subManager: SubManager,
) : ClearRepository {
    override suspend fun clear() {
        firebaseAuth.signOut()
        fileService.delete()
        bestWordDao.delete()
        lessonsDao.delete()
        testsDao.delete()
        paragraphDao.delete()
        activeLessonDao.delete()
        articlesDao.delete()
        starsLessonDao.delete()
        topRepository.clear()
        // The discount is given once, a new sign-in must not bring it back
        val welcomeDiscountTime = subManager.welcomeDiscountTime
        storage.edit { it.clear() }
        subManager.welcomeDiscountTime = welcomeDiscountTime
        streakWidgetManager.update()
        wordWidgetManager.update()
        streakReminderManager.update()
    }
}
