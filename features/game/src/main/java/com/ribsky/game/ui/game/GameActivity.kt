package com.ribsky.game.ui.game

import android.view.MotionEvent
import androidx.activity.addCallback
import androidx.core.text.parseAsHtml
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.base.BaseActivity
import com.ribsky.common.utils.ext.AnimExt.Companion.popIn
import com.ribsky.common.utils.ext.AnimExt.Companion.pulse
import com.ribsky.common.utils.ext.AnimExt.Companion.zoomIn
import com.ribsky.common.utils.ext.TapExt.Companion.onAlertTap
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.TapExt.Companion.resultFeedback
import com.ribsky.common.utils.ext.TapExt.Companion.tapFeedback
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadImage
import com.ribsky.common.utils.party.Party
import com.ribsky.common.utils.party.celebrate
import com.ribsky.common.utils.sound.SoundHelper.playSound
import com.ribsky.common.utils.touch.TapToContinue
import com.ribsky.core.Resource
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorDialog
import com.ribsky.game.adapter.AnswerAdapter
import com.ribsky.game.databinding.ActivityGameBinding
import com.ribsky.game.databinding.ViewPlayerBinding
import com.ribsky.game.model.MatchState
import com.ribsky.game.model.MatchState.Stage
import com.ribsky.game.model.Player
import com.ribsky.game.model.QuestionModel
import com.ribsky.navigation.features.GameNavigation
import org.koin.androidx.viewmodel.ext.android.viewModel

class GameActivity :
    BaseActivity<GameViewModel, ActivityGameBinding>(ActivityGameBinding::inflate) {

    override val viewModel: GameViewModel by viewModel()

    private val testId: String by lazy {
        intent.getStringExtra(GameNavigation.KEY_GAME_TEST_ID).orEmpty()
    }

    private val tapToContinue by lazy {
        TapToContinue(this, with(binding) { listOf(btnExit, btnNextFirst, btnNextSecond) }) { goOn() }
    }

    private var isExitDialogOpen = false
    private val shownScores = mutableMapOf<Player, Int>()

    override fun initView() = with(binding) {
        initPlayer(Player.FIRST)
        initPlayer(Player.SECOND)
        btnExit.onTap { onBackPressedDispatcher.onBackPressed() }
        btnNextFirst.onTap { viewModel.goOn() }
        btnNextSecond.onTap { viewModel.goOn() }
        initBackPressed()
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        tapToContinue.onTouch(event)
        return super.dispatchTouchEvent(event)
    }

    private fun goOn() {
        binding.root.tapFeedback()
        viewModel.goOn()
    }

    private fun getPlayerBinding(player: Player): ViewPlayerBinding = when (player) {
        Player.FIRST -> binding.playerFirst
        Player.SECOND -> binding.playerSecond
    }

    private fun initPlayer(player: Player) = with(getPlayerBinding(player)) {
        btnReady.onTap {
            viewModel.setReady(player)
        }
        recyclerView.apply {
            layoutManager = GridLayoutManager(this@GameActivity, 1)
            // The players race: the result has to appear at once
            itemAnimator = null
            adapter = AnswerAdapter { answerId -> processAnswer(player, answerId) }
        }
    }

    private fun processAnswer(player: Player, answerId: Int) {
        viewModel.answer(player, answerId)?.let { binding.root.resultFeedback(it) }
    }

    override fun initObs() = with(viewModel) {
        load(testId)
        infoStatus.observe(this@GameActivity) { result ->
            when (result.status) {
                Resource.Status.LOADING -> showLoading()
                Resource.Status.SUCCESS -> showContent(result.data!!)
                Resource.Status.ERROR -> showErrorDialog(result.exception?.localizedMessage) { finish() }
            }
        }
        matchState.observe(this@GameActivity) { state ->
            binding.progressTime.isVisible = state.stage == Stage.QUESTION
            tapToContinue.setWaiting(state.stage == Stage.ANSWER)
            binding.btnNextFirst.isVisible = state.stage == Stage.ANSWER
            binding.btnNextSecond.isVisible = state.stage == Stage.ANSWER
            Player.entries.forEach { updatePlayer(it, state) }
        }
        countdown.observe(this@GameActivity) { seconds ->
            binding.root.tapFeedback(commonRaw.sound_pick)
            Player.entries.forEach {
                getPlayerBinding(it).tvCountdown.text = seconds.toString()
                getPlayerBinding(it).tvCountdown.zoomIn()
            }
        }
        timeLeft.observe(this@GameActivity) { percent ->
            binding.progressTime.setProgressCompat(percent, false)
        }
    }

    private fun showLoading() = with(binding) {
        containerContent.isGone = true
        progressLoading.isGone = false
    }

    private fun showContent(info: GameViewModel.GameInfo) = with(binding) {
        containerContent.isGone = false
        progressLoading.isGone = true
        playerFirst.tvName.text = info.user.name
        playerFirst.ivAccount.loadImage(info.user.image)
        playerSecond.tvName.text = "Гість"
        playerSecond.ivAccount.loadImage(commonDrawable.cat)
    }

    private fun updatePlayer(player: Player, state: MatchState) = with(getPlayerBinding(player)) {
        // A recreated screen shows the same result without the celebration
        val isJustFinished = state.isFinished && player in shownScores && !containerReady.isVisible
        containerReady.isVisible = state.stage == Stage.READY
        tvCountdown.isVisible = state.stage == Stage.COUNTDOWN
        containerQuestion.isVisible = state.question != null

        val score = state[player].score
        val isPointAdded = score > (shownScores.put(player, score) ?: score)
        tvScore.text = "$score : ${state[player.opponent].score}"
        if (isPointAdded) tvScore.pulse(1.3f)
        tvScore.contentDescription = "Рахунок ${tvScore.text}"
        tvStatus.text = getStatus(player, state)
        tvStatus.isGone = tvStatus.text.isEmpty()
        updateReady(player, state)
        updateQuestion(player, state)
        if (isJustFinished) {
            tvReadyTitle.popIn()
            // One sound for both players
            if (player == Player.FIRST) playSound(commonRaw.sound_end)
            if (score > state[player.opponent].score) konfettiView.celebrate(Party.burst)
        }
    }

    private fun ViewPlayerBinding.updateReady(player: Player, state: MatchState) {
        val isReady = state[player].isReady
        val score = state[player].score
        val opponentScore = state[player.opponent].score

        tvReadyTitle.text = when {
            !state.isFinished -> "Хто швидший?"
            score > opponentScore -> "Перемога! \uD83C\uDFC6"
            score < opponentScore -> "Цього разу не вийшло \uD83D\uDE3F"
            else -> "Нічия! \uD83E\uDD1D"
        }
        tvReadyDescription.text = if (state.isFinished) {
            "Рахунок $score : $opponentScore"
        } else {
            "Покладіть пристрій між собою. Бал отримує той, хто першим дасть правильну відповідь"
        }
        btnReady.text = when {
            isReady -> "Чекаємо на суперника"
            state.isFinished -> "Ще раз"
            else -> "Готово"
        }
        btnReady.isEnabled = !isReady
    }

    private fun ViewPlayerBinding.updateQuestion(player: Player, state: MatchState) {
        val question = state.question ?: return
        val pickedAnswerId = state[player].pickedAnswerId
        val isRevealed = state.stage == Stage.ANSWER

        tvQuestion.text = question.question.parseAsHtml()
        tvWord.text = question.word.parseAsHtml()
        tvWord.isGone = question.word.isBlank()

        // Half of a small screen has room for four answers only in two columns
        val isCompact = question.answers.size > 3 &&
                (resources.configuration.screenWidthDp >= 600 || question.answers.all { it.name.length <= MAX_COMPACT_ANSWER_LENGTH })
        (recyclerView.layoutManager as GridLayoutManager).spanCount = if (isCompact) 2 else 1
        (recyclerView.adapter as AnswerAdapter).submitList(
            question.answers.map { answer ->
                AnswerAdapter.Item(
                    id = answer.id,
                    name = answer.name,
                    status = getAnswerStatus(answer, pickedAnswerId, isRevealed),
                    isEnabled = !isRevealed && pickedAnswerId == null
                )
            }
        )
    }

    private fun getAnswerStatus(
        answer: QuestionModel.AnswerModel,
        pickedAnswerId: Int?,
        isRevealed: Boolean,
    ): AnswerAdapter.Status = when {
        answer.isCorrect && isRevealed -> AnswerAdapter.Status.CORRECT
        !answer.isCorrect && answer.id == pickedAnswerId -> AnswerAdapter.Status.WRONG
        else -> AnswerAdapter.Status.DEFAULT
    }

    private fun getStatus(player: Player, state: MatchState): String = when (state.stage) {
        Stage.READY, Stage.COUNTDOWN -> ""
        Stage.QUESTION -> when {
            state[player].pickedAnswerId != null -> "Неправильно"
            state[player.opponent].pickedAnswerId != null -> "Суперник помилився"
            else -> "Питання ${state.questionNumber} з ${state.questionsCount}"
        }

        Stage.ANSWER -> when {
            state.questionWinner == player -> "+1 бал!"
            state.questionWinner == player.opponent -> "Бал отримує суперник"
            state[player].pickedAnswerId != null && state[player.opponent].pickedAnswerId != null ->
                "Обидва помилилися"

            else -> "Час вийшов"
        }
    }

    private fun initBackPressed() {
        onBackPressedDispatcher.addCallback(this) {
            if (viewModel.isMatchRunning) showExitDialog() else finish()
        }
    }

    private fun showExitDialog() {
        if (isExitDialogOpen) return
        setExitDialogOpen(true)
        MaterialAlertDialogBuilder(this)
            .setTitle("Вихід")
            .setMessage("Ти дійсно хочеш вийти? Результат гри не збережеться")
            .setPositiveButton("Вийти", onAlertTap { finish() })
            .setNegativeButton("Відхилити", onAlertTap())
            .setOnDismissListener { setExitDialogOpen(false) }
            .show()
    }

    private fun setExitDialogOpen(isOpen: Boolean) {
        isExitDialogOpen = isOpen
        viewModel.isPaused = isOpen
    }

    override fun onResume() {
        super.onResume()
        viewModel.isPaused = isExitDialogOpen
    }

    override fun onPause() {
        super.onPause()
        viewModel.isPaused = true
    }

    override fun clear() {}

    private companion object {
        const val MAX_COMPACT_ANSWER_LENGTH = 12
    }
}
