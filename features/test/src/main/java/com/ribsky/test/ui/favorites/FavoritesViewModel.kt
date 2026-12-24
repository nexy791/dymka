package com.ribsky.test.ui.favorites

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ribsky.core.Resource
import com.ribsky.domain.model.stress.StressWordModel
import com.ribsky.domain.model.word.BaseWordModel
import com.ribsky.domain.usecase.save.SaveWordInteractor
import com.ribsky.domain.usecase.stress.StressInteractor
import com.ribsky.domain.usecase.test.GetTestContentUseCase
import com.ribsky.test.model.FavoriteModel
import com.ribsky.test.model.FavoriteModel.Group
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val saveWordInteractor: SaveWordInteractor,
    private val stressInteractor: StressInteractor,
    private val getTestContentUseCase: GetTestContentUseCase,
) : ViewModel() {

    private val _itemsStatus: MutableLiveData<Resource<List<FavoriteModel>>> = MutableLiveData()
    val itemsStatus: LiveData<Resource<List<FavoriteModel>>> get() = _itemsStatus

    private var words = emptyList<FavoriteModel.Word>()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _itemsStatus.value = Resource.loading(getItems())
            val ids = saveWordInteractor.getWordsIds().toSet()
            val stresses = stressInteractor.getWords().filter { it.savedId in ids }.map(::createStress)
            val isTestsNeeded = ids.any { !StressWordModel.isSavedId(it) }
            words = (if (isTestsNeeded) getTestWords(ids) else emptyList()) + stresses
            _itemsStatus.value = if (words.isEmpty() && isTestsNeeded) {
                Resource.error(Throwable("Не вдалося завантажити слова. Перевір підключення до інтернету та спробуй ще раз"))
            } else {
                Resource.success(getItems())
            }
        }
    }

    // The word stays in the list, so it can be saved again
    fun toggleWord(id: String) {
        val isSaved = saveWordInteractor.toggleWord(id)
        words = words.map { if (it.id == id) it.copy(isSaved = isSaved) else it }
        _itemsStatus.value = Resource.success(getItems())
    }

    private suspend fun getTestWords(ids: Set<String>): List<FavoriteModel.Word> =
        getTestContentUseCase.getContentAll().getOrNull().orEmpty()
            .filter { it.id in ids }
            .distinctBy { it.id }
            .map(::createWord)

    // Some questions have no separate word
    private fun createWord(word: BaseWordModel) = FavoriteModel.Word(
        id = word.id,
        group = Group.WORDS,
        title = word.originalWord.ifBlank { word.question },
        question = if (word.originalWord.isBlank()) "" else word.question,
        answer = word.translatedWords.filter { it.correct }.joinToString { it.name }
    )

    private fun createStress(word: StressWordModel) = FavoriteModel.Word(
        id = word.savedId,
        group = Group.STRESSES,
        title = word.word,
        stress = word.stress
    )

    private fun getItems(): List<FavoriteModel> = Group.entries.flatMap { group ->
        val groupWords = words.filter { it.group == group }
        if (groupWords.isEmpty()) emptyList()
        else listOf(FavoriteModel.Title(group, groupWords.any { it.isSaved })) + groupWords
    }
}
