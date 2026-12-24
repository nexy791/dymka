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
import com.ribsky.domain.usecase.test.TestInteractor
import com.ribsky.navigation.features.TestNavigation
import com.ribsky.test.model.FavoriteModel
import com.ribsky.test.model.FavoriteModel.Group
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val saveWordInteractor: SaveWordInteractor,
    private val stressInteractor: StressInteractor,
    private val getTestContentUseCase: GetTestContentUseCase,
    private val testInteractor: TestInteractor,
) : ViewModel() {

    private val _itemsStatus: MutableLiveData<Resource<List<FavoriteModel>>> = MutableLiveData()
    val itemsStatus: LiveData<Resource<List<FavoriteModel>>> get() = _itemsStatus

    /** Null when there is no limit. */
    val limit: Int? get() = saveWordInteractor.getLimit()
    val savedCount: Int get() = saveWordInteractor.getWordsIds().size

    private var words = emptyList<FavoriteModel.Word>()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _itemsStatus.value = Resource.loading(getItems())
            val ids = saveWordInteractor.getWordsIds().toSet()
            val stressResult = stressInteractor.getWords()
            val stresses = stressResult.getOrNull().orEmpty().filter { it.savedId in ids }.map(::createStress)
            val isTestsNeeded = ids.any { !StressWordModel.isSavedId(it) }
            val isStressMissing = stressResult.isFailure && ids.any(StressWordModel::isSavedId)
            words = (if (isTestsNeeded) getTestWords(ids) else emptyList()) + stresses
            if (limit != null) removeLostWords(ids - words.map { it.id }.toSet())
            _itemsStatus.value = if (words.isEmpty() && (isTestsNeeded || isStressMissing)) {
                Resource.error(Throwable("Не вдалося завантажити слова. Перевір підключення до інтернету та спробуй ще раз"))
            } else {
                Resource.success(getItems())
            }
        }
    }

    // A question may leave the tests with an update. It is not on the screen, so it must not take a free place
    private suspend fun removeLostWords(ids: Set<String>) {
        // Without the internet a word is only not loaded, it is not lost
        if (ids.any(StressWordModel::isSavedId) && stressInteractor.getWords().isFailure) return
        if (ids.any { !StressWordModel.isSavedId(it) } && !isContentComplete()) return
        ids.forEach(saveWordInteractor::deleteWord)
    }

    private suspend fun isContentComplete(): Boolean = testInteractor.getTests()
        .filter { it.id != TestNavigation.ALL_ID && it.id != TestNavigation.FAVORITES_ID && !it.isInProgress() }
        .all { getTestContentUseCase.getContent(it.content).isSuccess }

    // The word stays in the list, so it can be saved again. It had a place, so the limit is not asked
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
