package com.ribsky.data.repository

import com.ribsky.common.utils.internet.InternetManager
import com.ribsky.data.service.offline.time.TimeService
import com.ribsky.domain.exceptions.Exceptions
import com.ribsky.domain.repository.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DataRepositoryImpl(
    private val lessonsRepository: LessonRepository,
    private val testRepository: TestRepository,
    private val paragraphRepository: ParagraphRepository,
    private val bestWordRepository: BestWordRepository,
    private val timeService: TimeService,
    private val topRepository: TopRepository,
    private val articleRepository: ArticleRepository,
    private val internetManager: InternetManager,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) : DataRepository {

    // The other source is used when the first one fails
    override suspend fun getData(): Result<Unit> = runCatching {
        val isOnlineFirst = timeService.isNeedUpdate()
        load(isOnlineFirst)
            .onSuccess { if (!isOnlineFirst) loadMissingRanking() }
            .onFailure { error ->
                if (load(!isOnlineFirst).isFailure) throw error
            }
    }

    /** Everything else is already on the phone, so nobody waits for the ranking. */
    private fun loadMissingRanking() {
        scope.launch {
            runCatching {
                if (internetManager.isOnline() && !topRepository.isNotEmpty()) topRepository.loadUsers()
            }
        }
    }

    private suspend fun load(isOnline: Boolean): Result<Unit> =
        if (isOnline) loadOnline().onSuccess { timeService.saveLastTimeUpdate() } else loadOffline()

    private suspend fun loadOnline(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            if (internetManager.isOnline()) {
                val lessons = async { lessonsRepository.loadLessons() }
                val words = async { testRepository.loadBooks() }
                val paragraphs = async { paragraphRepository.loadParagraphs() }
                val best = async { bestWordRepository.loadWords() }
                // The lessons work without the ranking too. If it stays empty, the next start asks for it again
                launch { topRepository.loadUsers() }
                val articles = async { articleRepository.loadArticles() }

                val result = !lessons.await().getOrNull().isNullOrEmpty() &&
                        !words.await().getOrNull().isNullOrEmpty() &&
                        !paragraphs.await().getOrNull().isNullOrEmpty() &&
                        !best.await().getOrNull().isNullOrEmpty() &&
                        !articles.await().getOrNull().isNullOrEmpty()
                if (result) {
                    Result.success(Unit)
                } else {
                    val error: Result<Unit> = Result.failure(
                        lessons.await().exceptionOrNull() ?: words.await().exceptionOrNull()
                        ?: paragraphs.await().exceptionOrNull()
                        ?: best.await().exceptionOrNull() ?: articles.await().exceptionOrNull()
                        ?: Exception(Exceptions.UnknownException())
                    )
                    error
                }
            } else {
                Result.failure(Exceptions.NoInternetException())
            }
        }.getOrNull() ?: Result.failure(Exceptions.UnknownException())
    }

    private suspend fun loadOffline(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val lessonStatus = async { lessonsRepository.isNotEmpty() }
            val wordsStatus = async { testRepository.isNotEmpty() }
            val paragraphStatus = async { paragraphRepository.isNotEmpty() }
            val bestWordStatus = async { bestWordRepository.isNotEmpty() }
            val articlesStatus = async { articleRepository.isNotEmpty() }

             if (lessonStatus.await() && wordsStatus.await() && paragraphStatus.await() && bestWordStatus.await() && articlesStatus.await()) {
                Result.success(Unit)
            } else {
                Result.failure(Exceptions.NoInternetException())
            }
        }.getOrNull() ?: Result.failure(Exceptions.UnknownException())
    }
}
