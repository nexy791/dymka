package com.ribsky.test.ui.stress

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.view.MotionEvent
import androidx.activity.addCallback
import androidx.core.view.isGone
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.card.MaterialCardView
import com.ribsky.common.alias.commonColor
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.base.BaseActivity
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenAction
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.speak
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.withSpokenStress
import com.ribsky.common.utils.ext.AlertsExt.Companion.showExitAlert
import com.ribsky.common.utils.ext.AnimExt.Companion.countUp
import com.ribsky.common.utils.ext.AnimExt.Companion.popIn
import com.ribsky.common.utils.ext.AnimExt.Companion.pulse
import com.ribsky.common.utils.ext.AnimExt.Companion.resetMotion
import com.ribsky.common.utils.ext.AnimExt.Companion.shake
import com.ribsky.common.utils.ext.ResourceExt.Companion.color
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.TapExt.Companion.resultFeedback
import com.ribsky.common.utils.ext.TapExt.Companion.tapFeedback
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.common.utils.ext.WidthExt.Companion.limitContentWidth
import com.ribsky.common.utils.ext.getSavedText
import com.ribsky.common.utils.ext.observeNewPremium
import com.ribsky.common.utils.ext.showSaved
import com.ribsky.common.utils.party.Party
import com.ribsky.common.utils.party.celebrate
import com.ribsky.common.utils.sound.SoundHelper.playSound
import com.ribsky.common.utils.touch.TapToContinue
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorDialog
import com.ribsky.domain.model.stress.StressSet
import com.ribsky.navigation.features.ShopNavigation
import com.ribsky.navigation.features.ShopSource
import com.ribsky.navigation.features.offer
import com.ribsky.test.adapter.check.CheckAdapter
import com.ribsky.test.databinding.ActivityStressBinding
import com.ribsky.test.model.CheckItem
import com.ribsky.test.model.StressQuestionModel
import com.ribsky.test.model.StressQuestionModel.Side
import com.ribsky.test.ui.stress.StressViewModel.Progress
import com.ribsky.test.ui.stress.StressViewModel.State
import com.ribsky.test.utils.SwipeTouchListener
import com.ribsky.test.utils.createSaveLimitDialog
import com.ribsky.test.utils.finishWithResult
import com.ribsky.test.utils.showLearned
import com.ribsky.test.utils.withStress
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class StressActivity :
    BaseActivity<StressViewModel, ActivityStressBinding>(ActivityStressBinding::inflate) {

    override val viewModel: StressViewModel by viewModel()
    private val shopNavigation: ShopNavigation by inject()

    private val tapToContinue by lazy {
        TapToContinue(this, with(binding) { listOf(ivBack, ivLike, btnNext) }) { goOn() }
    }

    private val listListener = registerForActivityResult(StressListActivity.Contract()) { filter ->
        if (filter != null) viewModel.start(filter)
    }

    private val setsAdapter = CheckAdapter(::processSetClick)

    // Null while the answer is shown
    private var question: StressQuestionModel? = null

    override fun initView() {
        viewModel.isFavorites = intent.getBooleanExtra(KEY_FAVORITES, false)
        binding.content.limitContentWidth()
        initCards()
        initBtns()
        initList()
        initBackPressed()
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        tapToContinue.onTouch(event)
        return super.dispatchTouchEvent(event)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun initCards() = with(binding) {
        cardLeft.setOnClickListener { processAnswer(Side.LEFT) }
        cardRight.setOnClickListener { processAnswer(Side.RIGHT) }
        cardWord.setOnTouchListener(
            SwipeTouchListener(
                isEnabled = { question != null },
                onDrag = { progress ->
                    cardLeft.setScale(1 + (-progress).coerceAtLeast(0f) * PICK_SCALE)
                    cardRight.setScale(1 + progress.coerceAtLeast(0f) * PICK_SCALE)
                },
                onSwipe = { isRight -> processAnswer(if (isRight) Side.RIGHT else Side.LEFT) }
            )
        )
    }

    private fun MaterialCardView.setScale(scale: Float) {
        scaleX = scale
        scaleY = scale
    }

    private fun initBtns() = with(binding) {
        ivBack.onTap { onBackPressedDispatcher.onBackPressed() }
        ivLike.onTap(commonRaw.sound_pick) { likeWord() }
        btnNext.onTap { viewModel.goOn() }
        round.btnStart.onTap {
            viewModel.start()
        }
        round.btnExit.onTap { finishWithResult(viewModel.getResult()) }
    }

    // The saved words have their own list
    private fun initList() = with(binding.round) {
        if (viewModel.isFavorites) return@with
        ivProgressNext.isVisible = true
        cardProgress.onTap { listListener.launch(Unit) }
        cardProgress.setSpokenAction("показати всі слова")
        cardSets.isVisible = true
        listSets.layoutManager = LinearLayoutManager(this@StressActivity)
        listSets.adapter = setsAdapter
    }

    private fun processSetClick(set: CheckItem) {
        if (set.isClosed) {
            shopNavigation.offer(this, viewModel, ShopSource.STRESS)
        } else if (!viewModel.toggleSet(set.id)) {
            binding.round.cardSets.shake()
        }
    }

    private fun goOn() {
        binding.root.tapFeedback()
        viewModel.goOn()
    }

    // The heart also works while the answer is shown
    private fun likeWord() {
        val word = (viewModel.state.value as? State.Question)?.question?.word ?: return
        if (viewModel.canToggleWord(word)) {
            val isSaved = viewModel.toggleWord(word)
            binding.ivLike.showSaved(isSaved)
            binding.ivLike.pulse(1.25f)
            speak(getSavedText(isSaved))
        } else {
            showBottomSheetDialog(createSaveLimitDialog(shopNavigation, viewModel))
        }
    }

    private fun initBackPressed() {
        onBackPressedDispatcher.addCallback(this) {
            if (viewModel.isRunning) {
                showExitAlert(
                    positiveAction = { finishWithResult(viewModel.getResult()) },
                    negativeAction = {}
                )
            } else {
                finishWithResult(viewModel.getResult())
            }
        }
    }

    private fun processAnswer(side: Side) {
        val question = question ?: return
        this.question = null
        val isCorrect = question.isCorrect(side)
        binding.root.resultFeedback(isCorrect)
        viewModel.answer(isCorrect)
        showAnswer(question, side, isCorrect)
        setContinueShown(!isCorrect)
        val answer = question.word.word.withSpokenStress(listOf(question.word.stress))
        speak(if (isCorrect) "Правильно" else "Неправильно. Правильна відповідь: $answer")
    }

    private fun setContinueShown(isShown: Boolean) = with(binding) {
        tapToContinue.setWaiting(isShown)
        btnNext.isVisible = isShown
        tvSource.isInvisible = isShown
        if (isShown) btnNext.popIn()
    }

    private fun showAnswer(question: StressQuestionModel, side: Side, isCorrect: Boolean) = with(binding) {
        val picked = if (side == Side.LEFT) cardLeft else cardRight
        val other = if (side == Side.LEFT) cardRight else cardLeft
        val pickedColor = if (isCorrect) commonColor.answer_correct else commonColor.answer_wrong
        picked.setCardBackgroundColor(color(pickedColor))
        if (!isCorrect) other.setCardBackgroundColor(color(commonColor.answer_correct))
        if (isCorrect) picked.pulse(1.06f) else picked.shake()

        tvWord.text = question.word.word.withStress(question.word.stress)
        cardWord.animate().translationX(0f).rotation(0f).setStartDelay(0).setDuration(200).start()
    }

    override fun initObs() = with(viewModel) {
        load()
        observeNewPremium(this) { showReady() }
        // A recreated screen would take a second answer
        goOn()
        state.observe(this@StressActivity) { state: State ->
            val isRunning = state is State.Question
            binding.containerGame.isInvisible = !isRunning
            binding.round.root.isVisible = state is State.Ready || state is State.Finished
            binding.progressLoading.isVisible = state is State.Loading
            setContinueShown(false)
            when (state) {
                is State.Loading -> {}
                is State.Error -> showErrorDialog(state.exception, ::load) { finish() }
                is State.Ready -> showReady(state.progress)
                is State.Question -> showQuestion(state)
                is State.Finished -> showFinished(state)
            }
        }
    }

    private fun showReady(progress: Progress) = with(binding.round) {
        imageView.setImageResource(commonDrawable.cat_book)
        tvTitle.text = if (viewModel.isFavorites) "Обрані наголоси" else "Тренажер наголосів"
        val size = if (viewModel.isFavorites) "До 10 збережених слів" else "10 слів"
        tvDescription.isVisible = true
        setsAdapter.submitList(viewModel.getSets())
        tvDescription.text = "$size за раунд. Слово з помилкою повернеться ще раз"
        showLearned(progress.learnedCount, progress.totalCount)
        btnStart.text = "Почати"
    }

    private fun showFinished(state: State.Finished) = with(binding.round) {
        playSound(commonRaw.sound_end)
        imageView.setImageResource(commonDrawable.cat_like)
        imageView.popIn()
        tvTitle.countUp(state.score) { "З першого разу: $it з ${state.size}" }
        if (state.score == state.size) binding.konfettiView.celebrate(Party.burst)
        tvDescription.isGone = true
        setsAdapter.submitList(viewModel.getSets())
        showLearned(state.progress.learnedCount, state.progress.totalCount)
        btnStart.text = "Ще раунд"
        btnStart.isVisible = viewModel.hasWords
    }

    private fun showQuestion(state: State.Question) = with(binding) {
        val word = state.question.word.word
        progressRound.max = state.size
        progressRound.setProgressCompat(state.doneCount, true)

        listOf(cardLeft, cardRight).forEach {
            it.setCardBackgroundColor(color(commonColor.md_theme_light_surface))
            it.resetMotion()
        }
        tvWord.text = word
        tvSource.text = if (state.question.word.set == StressSet.EXAM) {
            "Наголоси за переліком слів програми ЗНО/НМТ"
        } else {
            "Слово з розширеного списку"
        }
        ivLike.showSaved(viewModel.isSaved(state.question.word))
        tvLeft.text = word.withStress(state.question.leftStress)
        tvRight.text = word.withStress(state.question.rightStress)
        cardLeft.contentDescription = word.withSpokenStress(listOf(state.question.leftStress))
        cardRight.contentDescription = word.withSpokenStress(listOf(state.question.rightStress))
        speak(word)

        cardWord.animate().cancel()
        cardWord.translationX = 0f
        cardWord.rotation = 0f
        cardWord.popIn()
        question = state.question
    }

    companion object {
        private const val PICK_SCALE = 0.08f
        private const val KEY_FAVORITES = "favorites"

        fun createFavoritesIntent(context: Context) =
            Intent(context, StressActivity::class.java).putExtra(KEY_FAVORITES, true)
    }
}
