package com.ribsky.lessons.ui.sheets

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ribsky.domain.model.article.BaseArticleModel
import com.ribsky.domain.usecase.article.GetArticlesUseCase
import com.ribsky.domain.usecase.file.IsContentExistsUseCase
import kotlinx.coroutines.launch

class SheetsViewModel(
    private val getArticlesUseCase: GetArticlesUseCase,
    private val isContentExistsUseCase: IsContentExistsUseCase,
) : ViewModel() {

    private val _sheets: MutableLiveData<List<BaseArticleModel>> = MutableLiveData()
    val sheets: LiveData<List<BaseArticleModel>> get() = _sheets

    fun getSheets(paragraphId: String) {
        viewModelScope.launch {
            _sheets.value = getArticlesUseCase.invoke()
                .filter { it.paragraphId == paragraphId && !it.isInProgress() }
                .sortedByDescending { it.sort }
        }
    }

    fun isFileExists(content: String) = isContentExistsUseCase.invoke(content)
}
