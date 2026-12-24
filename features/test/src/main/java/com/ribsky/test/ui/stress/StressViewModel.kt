package com.ribsky.test.ui.stress

import android.os.Bundle
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ribsky.analytics.Analytics
import com.ribsky.billing.manager.SubManager
import com.ribsky.common.base.BaseViewModel
import com.ribsky.common.utils.ext.ViewExt.Companion.formatWords
import com.ribsky.domain.model.stress.StressSet
import com.ribsky.domain.model.stress.StressWordModel
import com.ribsky.domain.usecase.config.GetDiscountUseCase
import com.ribsky.domain.usecase.save.SaveWordInteractor
import com.ribsky.domain.usecase.score.AddTestScoreUseCase
import com.ribsky.domain.usecase.stress.StressInteractor
import com.ribsky.navigation.features.TestNavigation
import com.ribsky.test.model.CheckItem
import com.ribsky.test.model.StressFilter
import com.ribsky.test.model.StressQuestionModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class StressViewModel(
    private val stressInteractor: StressInteractor,
    private val addTestScoreUseCase: AddTestScoreUseCase,
    private val saveWordInteractor: SaveWordInteractor,
    private val subManager: SubManager,
    private val getDiscountUseCase: GetDiscountUseCase,
) : BaseViewModel(subManager, getDiscountUseCase) {

    class Progress(val learnedCount: Int, val totalCount: Int)

    sealed class State {
        object Loading : State()
        class Error(val exception: Throwable) : State()
        class Ready(val progress: Progress) : State()
        class Question(val question: StressQuestionModel, val score: Int, val answeredCount: Int) : State()
        class Finished(
            val score: Int,
            val answeredCount: Int,
            val isPerfect: Boolean,
            val progress: Progress,
        ) : State()
    }

    private val _state: MutableLiveData<State> = MutableLiveData(State.Loading)
    val state: LiveData<State> get() = _state

    val isRunning: Boolean get() = _state.value is State.Question

    private var words = emptyList<StressWordModel>()

    private val chosenWords: List<StressWordModel>
        get() = stressInteractor.getSets(isSub).let { sets -> words.filter { it.set in sets } }

    private var round = StressRound(emptyList())

    private var isMistakeShown = false

    // Of all the rounds since the screen was opened
    private var totalScore = 0
    private var isStreakPassed = false

    fun getResult() = TestNavigation.Result(totalScore, isStreakPassed = isStreakPassed)

    /** Only the words that the user has saved. */
    var isFavorites = false

    /** The words that were picked in the list, the next rounds go on with them. */
    var filter = StressFilter.ALL
        private set

    val hasWords: Boolean get() = if (isFavorites) getSavedWords().isNotEmpty() else words.isNotEmpty()

    private fun getSavedWords(): List<StressWordModel> {
        val ids = saveWordInteractor.getWordsIds().toSet()
        return words.filter { it.savedId in ids }
    }

    fun load() {
        if (words.isNotEmpty()) return
        viewModelScope.launch {
            _state.value = State.Loading
            stressInteractor.getWords().fold(
                onSuccess = {
                    words = it
                    showReady()
                },
                onFailure = { _state.value = State.Error(it) }
            )
        }
    }

    /** Also after a purchase or another choice of the lists. */
    fun showReady() {
        if (words.isNotEmpty() && !isRunning) _state.value = State.Ready(getProgress())
    }

    /** The lists that a round is made of. */
    fun getSets(): List<CheckItem> {
        val sets = stressInteractor.getSets(isSub)
        return StressSet.entries.map { set ->
            CheckItem(
                id = set.name,
                title = if (set == StressSet.EXAM) "ЗНО/НМТ" else "Розширений",
                description = words.count { it.set == set }.formatWords().let { count ->
                    if (set == StressSet.EXAM) "$count із програми іспиту" else "Ще $count, у яких часто помиляються"
                },
                picture = if (set == StressSet.EXAM) {
                    CheckItem.Picture.Emoji("\uD83C\uDF93", "#CDE6F5")
                } else {
                    CheckItem.Picture.Emoji("\uD83D\uDCDA", "#F6D68A")
                },
                isChecked = set in sets,
                isClosed = set.hasPrem && !isSub
            )
        }
    }

    /** Returns false for the only chosen list: there would be nothing to learn. */
    fun toggleSet(id: String): Boolean {
        val sets = stressInteractor.getSets(isSub)
        val set = StressSet.valueOf(id)
        val newSets = if (set in sets) sets - set else sets + set
        if (newSets.isEmpty()) return false
        stressInteractor.setSets(newSets)
        Analytics.logEvent(Analytics.Event.stressSetSwitched(id.lowercase(), isOn = set in newSets))
        showReady()
        return true
    }

    fun isSaved(word: StressWordModel): Boolean = saveWordInteractor.isWordAdded(word.savedId)

    fun canToggleWord(word: StressWordModel): Boolean = saveWordInteractor.canToggleWord(word.savedId)

    fun toggleWord(word: StressWordModel): Boolean = saveWordInteractor.toggleWord(word.savedId)

    fun start(filter: StressFilter) {
        this.filter = filter
        start()
    }

    fun start() {
        if (isRunning || !hasWords) return
        Analytics.logEvent(Analytics.Event.START_STRESS)
        round = StressRound(
            if (isFavorites) getSavedWords().shuffled() else getRound()
        )
        showNext()
    }

    // The picked words run out: they are learned now
    private fun getRound(): List<StressWordModel> =
        stressInteractor.getRound(chosenWords, filter.isLearned).ifEmpty {
            filter = StressFilter.ALL
            stressInteractor.getRound(chosenWords)
        }

    fun answer(isCorrect: Boolean) {
        val round = round
        val word = round.word ?: return
        val isFirstAnswer = round.answer(isCorrect)
        if (isFirstAnswer) stressInteractor.saveAnswer(word, isCorrect)
        viewModelScope.launch {
            if (isFirstAnswer && isCorrect) {
                totalScore++
                if (addTestScoreUseCase.invoke(1)) isStreakPassed = true
            }
            // The right stress has to be read after a mistake: the user goes on with the button
            if (isCorrect) {
                delay(CORRECT_ANSWER_TIME)
                // The round could be finished in the meantime
                if (isRunning && round === this@StressViewModel.round) showNext()
            }
        }
        isMistakeShown = !isCorrect
    }

    /** Does nothing when there is no mistake on the screen. */
    fun goOn() {
        if (!isMistakeShown) return
        isMistakeShown = false
        showNext()
    }

    private fun showNext() {
        val word = round.word ?: return finish()
        _state.value = State.Question(StressQuestionModel.create(word), round.score, round.answeredCount)
    }

    /** The words have no end for the user, so every round can be stopped at any word. */
    fun finish() {
        if (!isRunning) return
        isMistakeShown = false
        val count = round.answeredCount
        _state.value = if (count == 0) {
            State.Ready(getProgress())
        } else {
            Analytics.logEvent(Analytics.Event.END_STRESS, Bundle().apply { putInt("words", count) })
            val isLong = count >= PERFECT_SIZE || round.word == null
            State.Finished(round.score, count, isPerfect = isLong && round.score == count, getProgress())
        }
    }

    private fun getProgress(): Progress {
        val learned = stressInteractor.getLearnedWords()
        return chosenWords.let { words -> Progress(words.count { it.word in learned }, words.size) }
    }

    private companion object {
        const val PERFECT_SIZE = 10
        const val CORRECT_ANSWER_TIME = 700L
    }
}
