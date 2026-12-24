package com.ribsky.articles.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ribsky.articles.model.ArticleItem
import com.ribsky.articles.model.ArticleList
import com.ribsky.articles.model.CategoryModel
import com.ribsky.billing.manager.SubManager
import com.ribsky.common.base.BaseViewModel
import com.ribsky.core.Resource
import com.ribsky.domain.model.article.BaseArticleModel
import com.ribsky.domain.usecase.article.ArticleMarksInteractor
import com.ribsky.domain.usecase.article.GetArticlesUseCase
import com.ribsky.domain.usecase.config.GetDiscountUseCase
import com.ribsky.domain.usecase.file.IsContentExistsUseCase
import kotlinx.coroutines.launch

class ArticlesViewModel(
    private val subManager: SubManager,
    private val articleMarksInteractor: ArticleMarksInteractor,
    private val getDiscountUseCase: GetDiscountUseCase,
    private val isContentExistsUseCase: IsContentExistsUseCase,
    private val getArticlesUseCase: GetArticlesUseCase,
) : BaseViewModel(subManager, getDiscountUseCase) {

    private val _categories: MutableLiveData<Resource<List<CategoryModel>>> = MutableLiveData()
    val categories: LiveData<Resource<List<CategoryModel>>> get() = _categories

    private val _articles: MutableLiveData<Resource<ArticleList>> = MutableLiveData()
    val articles: LiveData<Resource<ArticleList>> get() = _articles

    private var articlesList: List<BaseArticleModel> = emptyList()
    private var category: CategoryModel = CategoryModel.default().first()

    fun getArticles() {
        viewModelScope.launch {
            _articles.value = Resource.loading()
            articlesList = getArticlesUseCase.invoke().sortedByDescending { it.sort }
            category = CategoryModel.default().first()
            _categories.value = Resource.success(getCategories())
            _articles.value = Resource.success(ArticleList(getItems()))
        }
    }

    private fun getCategories(): List<CategoryModel> = CategoryModel.default() + articlesList
        .flatMap { it.categories }
        .groupingBy { it }
        .eachCount()
        .toList()
        .sortedByDescending { it.second }
        .map { CategoryModel(it.first, CategoryModel.Type.OTHER) }

    fun isFileExists(content: String) = isContentExistsUseCase.invoke(content)

    /** The saved stories are a part of Premium. */
    fun isOpen(category: CategoryModel): Boolean = category.type != CategoryModel.Type.SAVED || isSub

    fun getArticlesByCategory(category: CategoryModel) {
        this.category = category
        _categories.value = Resource.success(
            _categories.value?.data.orEmpty().map { it.copy(selected = it.name == category.name) }
        )
        _articles.value = Resource.success(ArticleList(getItems()))
    }

    /** The user comes back from an article: it may be read or saved now. */
    fun updateMarks() {
        if (_articles.value?.isSuccess != true) return
        _articles.value = Resource.success(ArticleList(getItems(), isUpdate = true))
    }

    private fun getItems(): List<ArticleItem> {
        val read = articleMarksInteractor.getRead()
        val articles = when (category.type) {
            CategoryModel.Type.ALL -> articlesList
            CategoryModel.Type.SAVED -> articleMarksInteractor.getSaved().let { saved -> articlesList.filter { it.id in saved } }
            CategoryModel.Type.UNREAD -> articlesList.filter { it.id !in read }
            CategoryModel.Type.OTHER -> articlesList.filter { category.name in it.categories }
        }
        return articles.map { ArticleItem(it, isRead = it.id in read) }
    }

    /** What to say when the filter has nothing to show. */
    val emptyMessage
        get() = when (category.type) {
            CategoryModel.Type.SAVED -> "Натисни на сердечко в добірці, і вона з’явиться тут"
            CategoryModel.Type.UNREAD -> "Усі добірки прочитано. Скоро будуть нові \uD83D\uDC08"
            else -> "Скоро тут з’являться добірки"
        }
}
