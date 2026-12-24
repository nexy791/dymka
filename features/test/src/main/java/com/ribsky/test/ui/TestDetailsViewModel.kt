package com.ribsky.test.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ribsky.billing.manager.SubManager
import com.ribsky.common.base.BaseViewModel
import com.ribsky.core.Resource
import com.ribsky.core.mapper.ResultMapper.Companion.asResource
import com.ribsky.domain.model.test.BaseTestModel
import com.ribsky.domain.model.user.BaseUserModel
import com.ribsky.domain.model.word.BaseWordModel
import com.ribsky.domain.usecase.config.GetDiscountUseCase
import com.ribsky.domain.usecase.save.SaveWordInteractor
import com.ribsky.domain.usecase.score.AddTestScoreUseCase
import com.ribsky.domain.usecase.test.GetTestContentUseCase
import com.ribsky.domain.usecase.test.TestInteractor
import com.ribsky.domain.usecase.user.GetUserUseCase
import com.ribsky.navigation.features.TestNavigation
import com.ribsky.test.model.WordModel
import com.ribsky.test.utils.Mistakes
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class TestDetailsViewModel(
    private val getTestContentUseCase: GetTestContentUseCase,
    private val getUserUseCase: GetUserUseCase,
    private val subManager: SubManager,
    private val addTestScoreUseCase: AddTestScoreUseCase,
    private val saveWordInteractor: SaveWordInteractor,
    private val testInteractor: TestInteractor,
    private val getDiscountUseCase: GetDiscountUseCase,
) : BaseViewModel(subManager, getDiscountUseCase) {

    private var words: List<WordModel> = emptyList()
    private val word: WordModel? get() = wordStatus.value?.data
    private var isFavorites = false
    private var nextWordJob: Job? = null

    private var _testStatus: MutableLiveData<Resource<BaseTestModel>> = MutableLiveData()
    val testStatus: LiveData<Resource<BaseTestModel>> get() = _testStatus

    private val _wordStatus: MutableLiveData<Resource<WordModel>> =
        MutableLiveData()
    val wordStatus: LiveData<Resource<WordModel>> get() = _wordStatus

    private val _userStatus: MutableLiveData<Resource<BaseUserModel>> =
        MutableLiveData()
    val userStatus: LiveData<Resource<BaseUserModel>> get() = _userStatus

    private var score = 0
    private var isStreakPassed = false
    private val mistakes = Mistakes()

    /** The question on the screen takes no more answers. */
    var isAnswered = false
        private set

    fun getScore(): Int = score

    fun getResult() = TestNavigation.Result(score, mistakes.getReview(), isStreakPassed)

    fun addMistake(answer: BaseWordModel.PickModel) {
        isAnswered = true
        word?.let { mistakes.add(it, answer) }
    }

    fun getTestInfo(id: String) {
        // Already loaded: the screen was recreated, the test goes on from the same question
        if (_testStatus.value?.isSuccess == true) return
        viewModelScope.launch {
            _testStatus.value = Resource.loading()
            val result = testInteractor.getTest(id)
            _testStatus.value = Resource.success(result)
        }
    }

    fun toggleWord(): Boolean {
        val word = word ?: return false
        word.isSaved = saveWordInteractor.toggleWord(word.id)
        return word.isSaved
    }

    fun getProfile() {
        if (_userStatus.value?.isSuccess == true) return
        viewModelScope.launch {
            _userStatus.value = Resource.loading()
            _userStatus.value = getUserUseCase.invoke().asResource()
        }
    }

    fun getContent(test: BaseTestModel) {
        if (words.isNotEmpty()) {
            if (isAnswered) generateNewWord()
            return
        }
        isFavorites = test.id == TestNavigation.FAVORITES_ID
        viewModelScope.launch {
            val result = when (test.id) {
                "all", TestNavigation.FAVORITES_ID -> getTestContentUseCase.getContentAll()
                else -> getTestContentUseCase.getContent(test.content)
            }
            result.fold(
                onSuccess = { list ->
                    words = list.map { WordModel(it) }
                    generateNewWord()
                },
                onFailure = { ex -> _wordStatus.value = Resource.error(ex) }
            )
        }
    }

    fun generateNewWord() {
        if (nextWordJob?.isActive == true) return
        nextWordJob = viewModelScope.launch {
            showNewWord()
            // The second tap of a double tap would skip the word
            delay(DOUBLE_TAP_TIME)
        }
    }

    private fun showNewWord() {
        // The same word twice in a row looks like a button that did nothing
        val pool = getWordsPool()
        val next = pool.filter { it.id != word?.id }.randomOrNull() ?: pool.firstOrNull()
        isAnswered = false
        _wordStatus.value = if (next != null) {
            Resource.success(next.toQuestion(saveWordInteractor.isWordAdded(next.id)))
        } else {
            Resource.error(Throwable(getEmptyMessage()))
        }
    }

    private fun getWordsPool(): List<WordModel> {
        if (!isFavorites) return words
        val ids = saveWordInteractor.getWordsIds().toSet()
        return words.filter { it.id in ids }
    }

    private fun getEmptyMessage() =
        if (isFavorites && words.isNotEmpty()) "В обраних ще немає слів. Познач слово сердечком у тесті, «Бліц» або «Наголосах»"
        else "Не вдалося завантажити слова. Перевір підключення до інтернету та спробуй ще раз"

    fun addScore() {
        isAnswered = true
        viewModelScope.launch {
            if (addTestScoreUseCase.invoke(1)) isStreakPassed = true
            score++
        }
    }

    private companion object {
        const val DOUBLE_TAP_TIME = 300L
    }
}
