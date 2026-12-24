package com.ribsky.test.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ribsky.analytics.Analytics
import com.ribsky.billing.manager.SubManager
import com.ribsky.common.base.BaseViewModel
import com.ribsky.core.Event
import com.ribsky.core.Resource
import com.ribsky.core.mapper.ResultMapper.Companion.asResource
import com.ribsky.domain.model.mistake.MistakesModel
import com.ribsky.domain.model.test.BaseTestModel
import com.ribsky.domain.model.test.WrongAnswer
import com.ribsky.domain.model.user.BaseUserModel
import com.ribsky.domain.model.word.BaseWordModel
import com.ribsky.domain.repository.ExplainRepository
import com.ribsky.domain.usecase.bot.ExplainMistakeUseCase
import com.ribsky.domain.usecase.bot.GetBotLimitUseCase
import com.ribsky.domain.usecase.config.GetDiscountUseCase
import com.ribsky.domain.usecase.mistakes.MistakesInteractor
import com.ribsky.domain.usecase.moderation.ModerationInteractor
import com.ribsky.domain.usecase.save.SaveWordInteractor
import com.ribsky.domain.usecase.score.AddTestScoreUseCase
import com.ribsky.domain.usecase.test.GetTestContentUseCase
import com.ribsky.domain.usecase.test.TestInteractor
import com.ribsky.domain.usecase.test.TestProgressInteractor
import com.ribsky.domain.usecase.user.GetUserUseCase
import com.ribsky.navigation.features.BotNavigation
import com.ribsky.navigation.features.TestNavigation
import com.ribsky.navigation.features.toMistakes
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
    private val mistakesInteractor: MistakesInteractor,
    private val testInteractor: TestInteractor,
    private val getDiscountUseCase: GetDiscountUseCase,
    private val testProgressInteractor: TestProgressInteractor,
    private val explainMistakeUseCase: ExplainMistakeUseCase,
    private val getBotLimitUseCase: GetBotLimitUseCase,
    private val moderationInteractor: ModerationInteractor,
) : BaseViewModel(subManager, getDiscountUseCase) {

    /** The words of the cat about a mistake. */
    sealed class Explanation {
        object Offer : Explanation()
        object Loading : Explanation()
        class Text(val text: String) : Explanation()
        object Error : Explanation()

        /** The cat does not speak about this text, there is no use to ask again. */
        object Refused : Explanation()

        /** The answers of the day are over. */
        object Limit : Explanation()
    }

    class Report(val text: String, val isSent: Boolean)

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

    // Null while there is nothing to explain
    private val _explanation: MutableLiveData<Explanation?> = MutableLiveData()
    val explanation: LiveData<Explanation?> get() = _explanation

    private val _reportStatus: Event<Report> = Event()
    val reportStatus: LiveData<Report> get() = _reportStatus

    private var testId = ""
    private var isClosed = false
    private var shownIds = emptySet<String>()
    private var lastMistake: BotNavigation.Mistake? = null
    private var explainJob: Job? = null

    private var answersCount = 0
    private var score = 0
    private var isStreakPassed = false
    private val mistakes = Mistakes()

    /** The question on the screen takes no more answers. */
    var isAnswered = false
        private set

    fun getScore(): Int = score

    // The subscription may come in the middle of the test
    private val isTrial: Boolean get() = isClosed && !isSub
    private val trialLeft: Int get() = testProgressInteractor.getTrialLeft(testId)

    /** The number of the free question on the screen, null in an open test. */
    val trialNumber: Int? get() = if (isTrial) TestProgressInteractor.TRIAL_SIZE - trialLeft + 1 else null

    /** The last free question is answered. */
    val isTrialOver: Boolean get() = isTrial && isAnswered && trialLeft == 0

    fun getResult(): TestNavigation.Result {
        val review = mistakes.getReview()
        review?.let { mistakesInteractor.save(it.toMistakes(MistakesModel.Source.TEST, _testStatus.value?.data?.title.orEmpty())) }
        return TestNavigation.Result(
            score = score,
            review = review,
            isStreakPassed = isStreakPassed,
            total = answersCount,
            isTrialOver = isTrialOver
        )
    }

    fun addMistake(answer: BaseWordModel.PickModel) {
        saveAnswer(isCorrect = false)
        lastMistake = word?.let { mistakes.add(it, answer) }
        if (lastMistake != null) _explanation.value = Explanation.Offer
    }

    private fun saveAnswer(isCorrect: Boolean) {
        isAnswered = true
        answersCount++
        if (isFavorites) return
        testProgressInteractor.addAnswer(testId, isCorrect)
        if (!isTrial) return
        if (testProgressInteractor.isTrialAvailable()) Analytics.logEvent(Analytics.Event.START_TRIAL)
        testProgressInteractor.addTrialAnswer(testId)
        if (isTrialOver) Analytics.logEvent(Analytics.Event.END_TRIAL)
    }

    val correctAnswer: String get() = lastMistake?.correct.orEmpty()

    /** Asks the cat, but only once: the same answer can be read again. */
    fun explain() {
        val mistake = lastMistake ?: return
        if (explainJob?.isActive == true) return
        if (_explanation.value is Explanation.Text || _explanation.value is Explanation.Refused) return
        Analytics.logEvent(Analytics.Event.BOT_EXPLAIN_FROM_TEST)
        explainJob = viewModelScope.launch {
            _explanation.value = Explanation.Loading
            _explanation.value = explainMistakeUseCase.invoke(mistake.toWrongAnswer()).fold(
                onSuccess = {
                    Analytics.logEvent(Analytics.Event.BOT_ANSWER)
                    Explanation.Text(it)
                },
                onFailure = {
                    when (it) {
                        is ExplainRepository.LimitException -> Explanation.Limit
                        is ExplainRepository.RefusedException -> {
                            Analytics.logEvent(Analytics.Event.BOT_REFUSED)
                            Explanation.Refused
                        }
                        else -> {
                            Analytics.logEvent(Analytics.Event.BOT_ANSWER_ERROR)
                            Explanation.Error
                        }
                    }
                }
            )
        }
    }

    /** What the chat goes on with, null when there is no explanation yet. */
    val talk: BotNavigation.Talk?
        get() {
            val answer = (_explanation.value as? Explanation.Text)?.text ?: return null
            return lastMistake?.let { BotNavigation.Talk(it, answer) }
        }

    private fun BotNavigation.Mistake.toWrongAnswer() = WrongAnswer(task, options, picked, correct)

    /** How many times a day the cat answers, here and in the chat. */
    val dailyAnswers: Int get() = getBotLimitUseCase.invoke().daily

    /** The sheet about the limit is closed. */
    fun onLimitShown() {
        if (_explanation.value is Explanation.Limit) _explanation.value = Explanation.Offer
    }

    /** The explanation leaves the screen at once, its text stays for another try. */
    fun reportExplanation() {
        val text = (_explanation.value as? Explanation.Text)?.text ?: return
        _explanation.value = null
        reportExplanation(text)
    }

    fun reportExplanation(text: String) {
        viewModelScope.launch {
            _reportStatus.value = Report(text, moderationInteractor.reportBotAnswer(text).isSuccess)
        }
    }

    val canToggleWord: Boolean get() = word?.let { saveWordInteractor.canToggleWord(it.id) } == true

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
        testId = test.id
        isFavorites = test.id == TestNavigation.FAVORITES_ID
        isClosed = test.hasPrem && !isFavorites
        viewModelScope.launch {
            val result = if (isFavorites) getTestContentUseCase.getContentAll()
            else getTestContentUseCase.getContent(test.content)
            result.fold(
                onSuccess = { list ->
                    words = list.map { WordModel(it) }
                    generateNewWord()
                },
                onFailure = { ex -> _wordStatus.value = Resource.error(ex) }
            )
        }
    }

    /** Null when the questions are here but there is nothing to ask: all the hearts were taken off. */
    val contentRetry: (() -> Unit)?
        get() = testStatus.value?.data?.takeIf { words.isEmpty() }?.let { test -> { getContent(test) } }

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
        explainJob?.cancel()
        lastMistake = null
        _explanation.value = null
        next?.let { shownIds = shownIds + it.id }
        _wordStatus.value = if (next != null) {
            Resource.success(next.toQuestion(saveWordInteractor.isWordAdded(next.id)))
        } else {
            Resource.error(Throwable(getEmptyMessage()))
        }
    }

    private fun getWordsPool(): List<WordModel> {
        // Each of the few free questions has to be a new one
        if (isTrial) return if (trialLeft > 0) words.filter { it.id !in shownIds }.ifEmpty { words } else emptyList()
        if (!isFavorites) return words
        val ids = saveWordInteractor.getWordsIds().toSet()
        return words.filter { it.id in ids }
    }

    private fun getEmptyMessage() = when {
        isTrial && words.isNotEmpty() -> "Безкоштовні запитання закінчилися. Далі — у Преміумі"
        isFavorites && words.isNotEmpty() -> "В обраних ще немає слів. Познач слово сердечком у тесті, «Бліц» або «Наголосах»"
        else -> "Не вдалося завантажити слова. Перевір підключення до інтернету та спробуй ще раз"
    }

    fun addScore() {
        saveAnswer(isCorrect = true)
        viewModelScope.launch {
            if (addTestScoreUseCase.invoke(1)) isStreakPassed = true
            score++
        }
    }

    private companion object {
        const val DOUBLE_TAP_TIME = 300L
    }
}
