package com.ribsky.game.ui.game

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ribsky.analytics.Analytics
import com.ribsky.core.Resource
import com.ribsky.domain.model.test.BaseTestModel
import com.ribsky.domain.model.user.BaseUserModel
import com.ribsky.domain.usecase.test.GetTestContentUseCase
import com.ribsky.domain.usecase.test.TestInteractor
import com.ribsky.domain.usecase.user.GetUserUseCase
import com.ribsky.game.manager.MatchManager
import com.ribsky.game.model.MatchState
import com.ribsky.game.model.MatchState.Stage
import com.ribsky.game.model.Player
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class GameViewModel(
    private val getUserUseCase: GetUserUseCase,
    private val testInteractor: TestInteractor,
    private val getTestContentUseCase: GetTestContentUseCase,
) : ViewModel() {

    class GameInfo(val user: BaseUserModel, val test: BaseTestModel)

    private var matchManager: MatchManager? = null

    private val _infoStatus: MutableLiveData<Resource<GameInfo>> = MutableLiveData()
    val infoStatus: LiveData<Resource<GameInfo>> get() = _infoStatus

    private val _matchState: MutableLiveData<MatchState> = MutableLiveData()
    val matchState: LiveData<MatchState> get() = _matchState

    private val _countdown: MutableLiveData<Int> = MutableLiveData()
    val countdown: LiveData<Int> get() = _countdown

    /** Time left for the current question, 0..100. */
    private val _timeLeft: MutableLiveData<Int> = MutableLiveData()
    val timeLeft: LiveData<Int> get() = _timeLeft

    /** The match stands still while the app is in the background or the exit dialog is open. */
    var isPaused = false

    private var isContinued = false

    val isMatchRunning: Boolean get() = (_matchState.value?.stage ?: Stage.READY) != Stage.READY

    fun load(testId: String) {
        if (_infoStatus.value?.isLoading == true || _infoStatus.value?.isSuccess == true) return
        viewModelScope.launch {
            _infoStatus.value = Resource.loading()
            _infoStatus.value = runCatching {
                val user = getUserUseCase.invoke().getOrThrow()
                val test = testInteractor.getTest(testId)
                val words = when (testId) {
                    "all" -> getTestContentUseCase.getContentAll()
                    else -> getTestContentUseCase.getContent(test.content)
                }.getOrThrow()

                val manager = MatchManager(words)
                check(manager.hasQuestions) {
                    "Не вдалося завантажити слова. Перевір підключення до інтернету та спробуй ще раз"
                }
                matchManager = manager
                publish()
                GameInfo(user, test)
            }.fold(
                onSuccess = { Resource.success(it) },
                onFailure = { Resource.error(it) }
            )
        }
    }

    fun setReady(player: Player) {
        val manager = matchManager ?: return
        val isEveryoneReady = manager.setReady(player)
        publish()
        if (isEveryoneReady) startMatch(manager)
    }

    /** Returns null when the player cannot answer now. */
    fun answer(player: Player, answerId: Int): Boolean? {
        val isCorrect = matchManager?.answer(player, answerId)
        publish()
        return isCorrect
    }

    fun goOn() {
        isContinued = true
    }

    private fun startMatch(manager: MatchManager) {
        Analytics.logEvent(Analytics.Event.START_GAME)
        manager.startCountdown()
        viewModelScope.launch {
            _countdown.value = COUNTDOWN_SECONDS
            publish()
            for (second in COUNTDOWN_SECONDS downTo 1) {
                _countdown.value = second
                wait(1000)
            }
            while (manager.nextQuestion()) {
                _timeLeft.value = 100
                publish()
                wait(QUESTION_TIME) { left ->
                    _timeLeft.value = (left * 100 / QUESTION_TIME).toInt()
                    manager.state.stage == Stage.QUESTION
                }
                if (manager.state.stage == Stage.QUESTION) {
                    manager.finishQuestion()
                    publish()
                }
                // Without a winner the right answer has to be read: the players go on by themselves
                isContinued = false
                wait(if (manager.state.questionWinner != null) WIN_TIME else Long.MAX_VALUE) { !isContinued }
            }
            Analytics.logEvent(Analytics.Event.END_GAME)
            manager.finishMatch()
            publish()
        }
    }

    /** [delay] that does not count the time spent on pause. Stops early when [onTick] returns false. */
    private suspend fun wait(time: Long, onTick: (left: Long) -> Boolean = { true }) {
        var left = time
        while (left > 0 && onTick(left)) {
            delay(TICK)
            if (!isPaused) left -= TICK
        }
    }

    private fun publish() {
        matchManager?.let { _matchState.value = it.state }
    }

    private companion object {
        const val COUNTDOWN_SECONDS = 3
        const val QUESTION_TIME = 20_000L
        const val WIN_TIME = 1_500L
        const val TICK = 50L
    }
}
