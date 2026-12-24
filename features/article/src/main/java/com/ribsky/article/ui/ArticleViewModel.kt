package com.ribsky.article.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ribsky.billing.manager.SubManager
import com.ribsky.common.base.BaseViewModel
import com.ribsky.core.Resource
import com.ribsky.core.mapper.ResultMapper.Companion.asResource
import com.ribsky.domain.model.article.BaseArticleModel
import com.ribsky.domain.model.article.slider.BaseSliderModel
import com.ribsky.domain.model.test.BaseTestModel
import com.ribsky.domain.usecase.article.ArticleMarksInteractor
import com.ribsky.domain.usecase.article.GetArticleContentUseCase
import com.ribsky.domain.usecase.article.GetArticleUseCase
import com.ribsky.domain.usecase.article.GetArticlesUseCase
import com.ribsky.domain.usecase.config.GetDiscountUseCase
import com.ribsky.domain.usecase.file.IsContentExistsUseCase
import com.ribsky.domain.usecase.save.SaveWordInteractor
import com.ribsky.domain.usecase.streak.GetCurrentStreakUseCase
import com.ribsky.domain.usecase.test.TestInteractor
import com.ribsky.domain.usecase.test.TestProgressInteractor
import kotlinx.coroutines.launch

class ArticleViewModel(
    private val getArticleContentUseCase: GetArticleContentUseCase,
    private val getArticleUseCase: GetArticleUseCase,
    private val getArticlesUseCase: GetArticlesUseCase,
    private val articleMarksInteractor: ArticleMarksInteractor,
    private val testInteractor: TestInteractor,
    private val testProgressInteractor: TestProgressInteractor,
    private val saveWordInteractor: SaveWordInteractor,
    private val isContentExistsUseCase: IsContentExistsUseCase,
    private val getCurrentStreakUseCase: GetCurrentStreakUseCase,
    private val subManager: SubManager,
    private val getDiscountUseCase: GetDiscountUseCase,
) : BaseViewModel(subManager, getDiscountUseCase) {

    private val _articleStatus: MutableLiveData<Resource<BaseArticleModel>> = MutableLiveData()
    val articleStatus: LiveData<Resource<BaseArticleModel>> = _articleStatus

    private val _contentStatus: MutableLiveData<Resource<BaseSliderModel>> = MutableLiveData()
    val contentStatus: LiveData<Resource<BaseSliderModel>> = _contentStatus

    private val _endingStatus: MutableLiveData<Ending> = MutableLiveData()
    val endingStatus: LiveData<Ending> get() = _endingStatus

    private val article: BaseArticleModel? get() = _articleStatus.value?.data

    val currentStreak get() = getCurrentStreakUseCase.invoke()

    val isSaved: Boolean get() = article?.id in articleMarksInteractor.getSaved()

    fun getArticle(articleId: String) {
        viewModelScope.launch {
            _articleStatus.value = Resource.loading()
            val article = getArticleUseCase.invoke(articleId)
            _articleStatus.value = Resource.success(article)
            _endingStatus.value = Ending(getTest(article), getNext(article))
        }
    }

    fun getContent(content: String) {
        viewModelScope.launch {
            _contentStatus.value = getArticleContentUseCase.invoke(content).asResource()
        }
    }

    // The test may be gone from the server, then the article ends without it
    private suspend fun getTest(article: BaseArticleModel): BaseTestModel? = article.testId
        ?.let { id -> testInteractor.getTests().find { it.id == id } }
        ?.takeUnless { it.isInProgress() }

    /** The next article that is not read yet, in the order of the list and then from its beginning. */
    private suspend fun getNext(article: BaseArticleModel): BaseArticleModel? {
        val articles = getArticlesUseCase.invoke().sortedByDescending { it.sort }
        val index = articles.indexOfFirst { it.id == article.id }
        val others = (articles.drop(index + 1) + articles.take(index.coerceAtLeast(0))).filterNot { it.isInProgress() }
        val read = articleMarksInteractor.getRead()
        return others.firstOrNull { it.id !in read } ?: others.firstOrNull()
    }

    /** How many slides wait for Premium, null when the whole article is open. */
    fun getClosedCount(slides: Int): Int? =
        (slides - OPEN_SLIDES).takeIf { article?.hasPrem == true && !isSub && it > 0 }

    fun setRead() {
        article?.let { articleMarksInteractor.setRead(it.id) }
    }

    /** Without Premium a story can only leave the saved ones. */
    val canToggleSaved: Boolean get() = isSub || isSaved

    fun toggleSaved(): Boolean = article?.let { articleMarksInteractor.toggleSaved(it.id) } ?: false

    fun isFileExists(content: String) = isContentExistsUseCase.invoke(content)

    fun hasTrial(test: BaseTestModel): Boolean = testProgressInteractor.getTrialLeft(test.id) > 0

    fun isWordSaved(id: String): Boolean = saveWordInteractor.isWordAdded(id)

    fun canToggleWord(id: String): Boolean = saveWordInteractor.canToggleWord(id)

    fun toggleWord(id: String) {
        saveWordInteractor.toggleWord(id)
    }

    /** Where to go after the last slide. */
    class Ending(val test: BaseTestModel?, val next: BaseArticleModel?)

    companion object {
        const val OPEN_SLIDES = 2
    }
}
