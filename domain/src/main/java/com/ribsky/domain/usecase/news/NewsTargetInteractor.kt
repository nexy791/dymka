package com.ribsky.domain.usecase.news

import com.ribsky.domain.model.article.BaseArticleModel
import com.ribsky.domain.model.lesson.BaseLessonModel
import com.ribsky.domain.model.test.BaseTestModel
import com.ribsky.domain.usecase.article.ArticleMarksInteractor
import com.ribsky.domain.usecase.article.GetArticlesUseCase
import com.ribsky.domain.usecase.lesson.NextLessonInteractor
import com.ribsky.domain.usecase.test.TestInteractor
import com.ribsky.domain.usecase.test.TestProgressInteractor

/** The news come without a name: the phone picks a random thing that this user can open, a new one if there is any. */
interface NewsTargetInteractor {

    suspend fun getStory(isSub: Boolean): BaseArticleModel?

    suspend fun getTest(isSub: Boolean): BaseTestModel?

    suspend fun getLesson(isSub: Boolean): BaseLessonModel?
}

class NewsTargetInteractorImpl(
    private val getArticlesUseCase: GetArticlesUseCase,
    private val articleMarksInteractor: ArticleMarksInteractor,
    private val testInteractor: TestInteractor,
    private val testProgressInteractor: TestProgressInteractor,
    private val nextLessonInteractor: NextLessonInteractor,
) : NewsTargetInteractor {

    override suspend fun getStory(isSub: Boolean): BaseArticleModel? {
        val read = articleMarksInteractor.getRead()
        return getArticlesUseCase.invoke()
            .filter { !it.isInProgress() && (isSub || !it.hasPrem) }
            .pick { it.id !in read }
    }

    override suspend fun getTest(isSub: Boolean): BaseTestModel? = testInteractor.getTests()
        .filter { !it.isInProgress() && (isSub || !it.hasPrem) }
        .pick { testProgressInteractor.getAnswers(it.id).share == null }

    override suspend fun getLesson(isSub: Boolean): BaseLessonModel? =
        nextLessonInteractor.getOpenLessons(isSub).pick { !it.isDone }

    private fun <T> List<T>.pick(isNew: (T) -> Boolean): T? = filter(isNew).randomOrNull() ?: randomOrNull()
}
