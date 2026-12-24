package com.ribsky.test.ui.blitz

import android.os.SystemClock
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ribsky.analytics.Analytics
import com.ribsky.billing.manager.SubManager
import com.ribsky.common.base.BaseViewModel
import com.ribsky.core.Resource
import com.ribsky.domain.model.top.BlitzPlace
import com.ribsky.domain.model.word.BaseWordModel
import com.ribsky.domain.usecase.blitz.BlitzInteractor
import com.ribsky.domain.usecase.config.GetDiscountUseCase
import com.ribsky.domain.usecase.save.SaveWordInteractor
import com.ribsky.domain.usecase.score.AddTestScoreUseCase
import com.ribsky.domain.usecase.test.GetTestContentUseCase
import com.ribsky.domain.usecase.test.TestInteractor
import com.ribsky.domain.usecase.top.TopInteractor
import com.ribsky.navigation.features.TestNavigation
import com.ribsky.test.model.WordModel
import com.ribsky.test.utils.Mistakes
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class BlitzViewModel(
    private val testInteractor: TestInteractor,
    private val getTestContentUseCase: GetTestContentUseCase,
    private val addTestScoreUseCase: AddTestScoreUseCase,
    private val blitzInteractor: BlitzInteractor,
    private val subManager: SubManager,
    private val getDiscountUseCase: GetDiscountUseCase,
    private val saveWordInteractor: SaveWordInteractor,
    private val topInteractor: TopInteractor,
) : BaseViewModel(subManager, getDiscountUseCase) {

    sealed class Stage {
        object Ready : Stage()
        object Running : Stage()
        class Finished(val score: Int, val isNewRecord: Boolean) : Stage()
    }

    private val _stageStatus: MutableLiveData<Resource<Stage>> = MutableLiveData()
    val stageStatus: LiveData<Resource<Stage>> get() = _stageStatus

    private val _word: MutableLiveData<WordModel> = MutableLiveData()
    val word: LiveData<WordModel> get() = _word

    private val _score: MutableLiveData<Int> = MutableLiveData(0)
    val score: LiveData<Int> get() = _score

    // Null while it is not known: without the internet it never will be
    private val _place: MutableLiveData<BlitzPlace?> = MutableLiveData()
    val place: LiveData<BlitzPlace?> get() = _place

    // One request for all the rounds, it has the whole minute of the first one
    private var ranking: Deferred<Result<Unit>>? = null

    /** In milliseconds. */
    private val _timeLeft: MutableLiveData<Long> = MutableLiveData(TIME)
    val timeLeft: LiveData<Long> get() = _timeLeft

    /** The time stands still while the app is in the background or the exit dialog is open. */
    var isPaused = false

    val record: Int get() = blitzInteractor.getRecord()

    val isRunning: Boolean get() = _stageStatus.value?.data is Stage.Running

    private var words: List<WordModel> = emptyList()
    private var questions: Iterator<WordModel> = words.iterator()
    private var nextWordJob: Job? = null

    var isMistakeShown = false
        private set

    // Of all the rounds since the screen was opened
    private var totalScore = 0
    private var answersCount = 0
    private var isStreakPassed = false
    private val mistakes = Mistakes()

    fun getResult() = TestNavigation.Result(
        score = totalScore,
        review = mistakes.getReview(),
        isStreakPassed = isStreakPassed,
        total = answersCount
    )

    fun load() {
        if (_stageStatus.value?.isLoading == true || words.isNotEmpty()) return
        viewModelScope.launch {
            _stageStatus.value = Resource.loading()
            words = loadWords()
            _stageStatus.value = if (words.isNotEmpty()) {
                Resource.success(Stage.Ready)
            } else {
                Resource.error(Throwable("Не вдалося завантажити слова. Перевір підключення до інтернету та спробуй ще раз"))
            }
        }
    }

    // A few tests are enough for a minute, the next ones are only needed when none of these could be loaded
    private suspend fun loadWords(): List<WordModel> {
        val tests = testInteractor.getTests().filter {
            it.id !in COLLECTIONS && !it.isInProgress() && (!it.hasPrem || subManager.isSub())
        }
        tests.shuffled().chunked(TESTS_COUNT).forEach { chunk ->
            val words = chunk
                .map { viewModelScope.async { getTestContentUseCase.getContent(it.content) } }
                .awaitAll()
                .flatMap { it.getOrNull().orEmpty() }
                .filter { word -> word.translatedWords.size > 1 && word.translatedWords.any { it.correct } }
                .map { WordModel(it) }
            if (words.isNotEmpty()) return words
        }
        return emptyList()
    }

    fun start() {
        if (words.isEmpty() || isRunning) return
        Analytics.logEvent(Analytics.Event.START_BLITZ)
        loadRanking()
        _place.value = null
        _score.value = 0
        _timeLeft.value = TIME
        _stageStatus.value = Resource.success(Stage.Running)
        nextWordJob?.cancel()
        showNextWord()
        viewModelScope.launch {
            var left = TIME
            var lastTick = SystemClock.elapsedRealtime()
            while (left > 0) {
                delay(TICK)
                val now = SystemClock.elapsedRealtime()
                if (!isPaused) left -= now - lastTick
                lastTick = now
                _timeLeft.value = left.coerceAtLeast(0)
            }
            finish()
        }
    }

    fun answer(answer: BaseWordModel.PickModel) {
        if (!isRunning) return
        answersCount++
        if (answer.correct) {
            _score.value = (_score.value ?: 0) + 1
            totalScore++
            viewModelScope.launch {
                if (addTestScoreUseCase.invoke(1)) isStreakPassed = true
            }
        } else {
            _word.value?.let { mistakes.add(it, answer) }
        }
        // The right answer has to be read after a mistake: the user goes on with the button
        isMistakeShown = !answer.correct
        if (isMistakeShown) return
        nextWordJob = viewModelScope.launch {
            delay(CORRECT_ANSWER_TIME)
            goOn()
        }
    }

    /** A question can be left without an answer, as in the tests. */
    fun goOn() {
        nextWordJob?.cancel()
        isMistakeShown = false
        if (isRunning) showNextWord()
    }

    private fun showNextWord() {
        if (!questions.hasNext()) questions = words.shuffled().iterator()
        val word = questions.next()
        _word.value = word.toQuestion(saveWordInteractor.isWordAdded(word.id))
    }

    val canToggleWord: Boolean get() = _word.value?.let { saveWordInteractor.canToggleWord(it.id) } == true

    fun toggleWord(): Boolean {
        val word = _word.value ?: return false
        word.isSaved = saveWordInteractor.toggleWord(word.id)
        return word.isSaved
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun loadRanking() {
        val isLoaded = ranking?.let { it.isActive || it.isCompleted && it.getCompleted().isSuccess } == true
        if (!isLoaded) ranking = viewModelScope.async { topInteractor.loadBlitz() }
    }

    // The result does not wait for it
    private fun showPlace() {
        viewModelScope.launch {
            if (ranking?.await()?.isSuccess == true && !isRunning) _place.value = topInteractor.getBlitzPlace()
        }
    }

    private fun finish() {
        Analytics.logEvent(Analytics.Event.END_BLITZ)
        val score = _score.value ?: 0
        val isNewRecord = blitzInteractor.saveScore(score)
        _stageStatus.value = Resource.success(Stage.Finished(score, isNewRecord))
        showPlace()
    }

    companion object {
        const val TIME = 60_000L

        private const val TICK = 50L

        private const val CORRECT_ANSWER_TIME = 350L

        private const val TESTS_COUNT = 5
        private val COLLECTIONS = setOf(TestNavigation.ALL_ID, TestNavigation.FAVORITES_ID)
    }
}
