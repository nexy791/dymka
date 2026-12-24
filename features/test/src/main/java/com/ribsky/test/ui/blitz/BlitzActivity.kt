package com.ribsky.test.ui.blitz

import android.view.MotionEvent
import androidx.activity.addCallback
import androidx.core.content.res.ResourcesCompat
import androidx.core.text.parseAsHtml
import androidx.core.view.isGone
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.SimpleOnItemTouchListener
import com.ribsky.common.alias.commonColor
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.alias.commonFont
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.base.BaseActivity
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.speak
import com.ribsky.common.utils.ext.AlertsExt.Companion.showExitAlert
import com.ribsky.common.utils.ext.AnimExt.Companion.countUp
import com.ribsky.common.utils.ext.AnimExt.Companion.popIn
import com.ribsky.common.utils.ext.AnimExt.Companion.pulse
import com.ribsky.common.utils.ext.ResourceExt.Companion.color
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.TapExt.Companion.resultFeedback
import com.ribsky.common.utils.ext.TapExt.Companion.tapFeedback
import com.ribsky.common.utils.ext.TapExt.Companion.tick
import com.ribsky.common.utils.ext.ViewExt.Companion.animateChanges
import com.ribsky.common.utils.ext.ViewExt.Companion.formatAnswers
import com.ribsky.common.utils.ext.ViewExt.Companion.formatTests
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.common.utils.ext.WidthExt.Companion.limitContentWidth
import com.ribsky.common.utils.ext.getSavedText
import com.ribsky.common.utils.party.Party
import com.ribsky.common.utils.party.celebrate
import com.ribsky.common.utils.sound.SoundHelper.playSound
import com.ribsky.common.utils.touch.TapToContinue
import com.ribsky.core.Resource
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorDialog
import com.ribsky.domain.model.top.BlitzPlace
import com.ribsky.navigation.features.ShopNavigation
import com.ribsky.test.adapter.test.TestAdapter
import com.ribsky.test.databinding.ActivityBlitzBinding
import com.ribsky.test.model.BlitzTime
import com.ribsky.test.model.WordModel
import com.ribsky.test.ui.blitz.BlitzViewModel.Stage
import com.ribsky.test.ui.blitz.settings.BlitzSettingsActivity
import com.ribsky.test.utils.EmojiMapper
import com.ribsky.test.utils.createSaveLimitDialog
import com.ribsky.test.utils.finishWithResult
import com.ribsky.test.utils.show
import com.ribsky.test.utils.showRecord
import com.ribsky.test.utils.showSaved
import com.ribsky.test.utils.speakQuestion
import com.ribsky.test.utils.speakResult
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class BlitzActivity :
    BaseActivity<BlitzViewModel, ActivityBlitzBinding>(ActivityBlitzBinding::inflate) {

    override val viewModel: BlitzViewModel by viewModel()
    private val shopNavigation: ShopNavigation by inject()

    private var mAdapter: TestAdapter? = null

    private val emojiMapper = EmojiMapper()
    private val tapToContinue by lazy {
        TapToContinue(this, with(binding) { listOf(ivBack, fabLike, btnNext) }) { goOn() }
    }

    private val settingsListener = registerForActivityResult(BlitzSettingsActivity.Contract()) { isSaved ->
        if (isSaved) viewModel.reload()
    }

    // Only one answer for a question
    private var isAnswered = false
    private var isDialogOpen = false
    private val defaultTimeColor by lazy { binding.tvTime.currentTextColor }

    override fun initView() {
        binding.content.limitContentWidth()
        initRecyclerView()
        initBtns()
        initBackPressed()
        binding.tvScore.typeface = ResourcesCompat.getFont(this, commonFont.e_ukraine_bold)
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        tapToContinue.onTouch(event)
        return super.dispatchTouchEvent(event)
    }

    private fun initRecyclerView() = with(binding.recyclerView) {
        mAdapter = TestAdapter({ isAnswered }) { answer, position ->
            isAnswered = true
            binding.root.resultFeedback(answer.correct)
            speakResult(answer, mAdapter?.currentList.orEmpty())
            mAdapter?.showAll(position)
            viewModel.answer(answer)
            if (!answer.correct) {
                tapToContinue.setWaiting(true)
                binding.btnNext.pulse(1.08f)
            }
        }
        layoutManager = LinearLayoutManager(this@BlitzActivity)
        adapter = mAdapter
        // The next question has to appear at once
        itemAnimator = null
        addOnItemTouchListener(object : SimpleOnItemTouchListener() {
            override fun onInterceptTouchEvent(rv: RecyclerView, e: MotionEvent): Boolean = isAnswered
        })
    }

    private fun initBtns() = with(binding) {
        ivBack.onTap { onBackPressedDispatcher.onBackPressed() }
        fabLike.onTap(commonRaw.sound_pick) { likeWord() }
        btnNext.onTap { viewModel.goOn() }
        round.btnStart.onTap {
            viewModel.start()
        }
        round.btnExit.onTap { finishWithResult(viewModel.getResult()) }
        round.cardSettings.isVisible = true
        round.cardSettings.onTap { settingsListener.launch(Unit) }
    }

    private fun goOn() {
        binding.root.tapFeedback()
        viewModel.goOn()
    }

    private fun likeWord() {
        if (viewModel.canToggleWord) {
            val isSaved = viewModel.toggleWord()
            binding.fabLike.showSaved(isSaved)
            binding.fabLike.pulse(1.25f)
            speak(getSavedText(isSaved))
            return
        }
        val dialog = createSaveLimitDialog(shopNavigation, viewModel)
        // The minute waits until the sheet is closed
        setDialogOpen(true)
        dialog.lifecycle.addObserver(LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_DESTROY) setDialogOpen(false)
        })
        showBottomSheetDialog(dialog)
    }

    private fun initBackPressed() {
        onBackPressedDispatcher.addCallback(this) {
            if (!viewModel.isRunning) {
                finishWithResult(viewModel.getResult())
                return@addCallback
            }
            if (isDialogOpen) return@addCallback
            setDialogOpen(true)
            showExitAlert(
                positiveAction = { finishWithResult(viewModel.getResult()) },
                negativeAction = {},
                onDismiss = { setDialogOpen(false) }
            )
        }
    }

    private fun setDialogOpen(isOpen: Boolean) {
        isDialogOpen = isOpen
        viewModel.isPaused = isOpen
    }

    override fun initObs() = with(viewModel) {
        load()
        // A recreated screen would take a second answer
        if (isMistakeShown) goOn()
        stageStatus.observe(this@BlitzActivity) { result ->
            binding.progressLoading.isVisible = result.status == Resource.Status.LOADING
            when (result.status) {
                Resource.Status.LOADING -> binding.round.root.isGone = true
                Resource.Status.SUCCESS -> updateStage(result.data!!)
                Resource.Status.ERROR -> showErrorDialog(result.exception, ::load) { finish() }
            }
        }
        word.observe(this@BlitzActivity) { updateWord(it) }
        score.observe(this@BlitzActivity) { updateScore(it) }
        place.observe(this@BlitzActivity) { updatePlace(it) }
        timeLeft.observe(this@BlitzActivity) { time ->
            // Rounded up: zero on the screen means that the time is over
            updateTime(((time + 999) / 1000).toInt())
            binding.progressTime.setProgressCompat((time * 100 / viewModel.time).toInt(), false)
        }
    }

    private fun updateScore(score: Int) = with(binding) {
        tvScore.setText(score.toString(), score > 0)
        tvScore.contentDescription = score.toString()
        val emoji = emojiMapper.getEmoji(score)
        if (tvScoreEmoji.text.toString() == emoji) return@with
        tvScoreEmoji.text = emoji
        if (score > 0) tvScoreEmoji.popIn()
    }

    private fun updateTime(seconds: Int) = with(binding.tvTime) {
        val description = "Залишилось секунд: $seconds"
        if (contentDescription == description) return@with
        contentDescription = description
        text = if (viewModel.settings.time > MINUTE) "%d:%02d".format(seconds / MINUTE, seconds % MINUTE) else "$seconds с"
        if (seconds == 30 || seconds == 10) speak(description)

        val isHurry = seconds in 1..HURRY_SECONDS
        val color = if (isHurry) color(commonColor.time_over) else defaultTimeColor
        setTextColor(color)
        binding.progressTime.setIndicatorColor(
            if (isHurry) color else color(commonColor.md_theme_light_primary)
        )
        if (isHurry) {
            pulse(1.25f)
            tick()
        }
    }

    private fun updateStage(stage: Stage) = with(binding) {
        val isRunning = stage is Stage.Running
        containerGame.isInvisible = !isRunning
        round.root.isGone = isRunning
        updateRecord()
        updateSettings()
        when (stage) {
            Stage.Ready -> {
                round.imageView.setImageResource(commonDrawable.cat_time)
                val time = BlitzTime.of(viewModel.settings.time).title
                val goal = viewModel.settings.goal
                round.tvTitle.text = "Бліц на $time ⚡"
                round.tvDescription.isVisible = true
                round.tvDescription.text = if (goal == null) {
                    "Дай якомога більше правильних відповідей за $time. Кожна з них — бал у рейтинг"
                } else {
                    "Дай $goal правильних відповідей за $time. Кожна з них — бал у рейтинг"
                }
                round.btnStart.text = "Почати"
            }

            is Stage.Finished -> {
                tapToContinue.setWaiting(false)
                playSound(if (stage.isNewRecord) commonRaw.sound_celebration else commonRaw.sound_end)
                round.imageView.setImageResource(commonDrawable.cat_book)
                round.imageView.popIn()
                round.tvTitle.countUp(stage.score) { "Правильних відповідей: $it" }
                if (stage.isNewRecord) {
                    konfettiView.celebrate(Party.burst)
                    round.cardProgress.pulse(1.05f)
                }
                round.tvDescription.isVisible = stage.goalTime != null
                round.tvDescription.text = "Мету досягнуто за ${stage.goalTime} с 🎯"
                round.tvProgressTitle.text = if (stage.isNewRecord) "Новий рекорд!" else "Твій рекорд"
                round.btnStart.text = "Ще раз"
            }

            Stage.Running -> {}
        }
    }

    private fun updatePlace(place: BlitzPlace?) = with(binding.round) {
        if (place != null) container.animateChanges()
        this.place.root.isVisible = place != null
        if (place != null) this.place.show(place, viewModel.record)
    }

    private fun updateSettings() {
        val settings = viewModel.settings
        val goal = settings.goal?.let { "до ${it.formatAnswers()}" } ?: "без ліміту"
        val tests = settings.tests?.size?.formatTests() ?: if (viewModel.isSub) "усі тести" else "безкоштовні тести"
        binding.round.tvSettings.text = "${BlitzTime.of(settings.time).shortTitle} · $goal · $tests"
    }

    private fun updateRecord() = with(binding) {
        val record = viewModel.record
        round.showRecord(record)
        tvRecord.text =
            if (record > 0) "Твій рекорд: ${record.formatAnswers()}" else "Скільки встигнеш за 60 секунд?"
        // The question needs the place on a low screen
        cardBlitz.isVisible = resources.configuration.screenHeightDp >= MIN_HEIGHT
    }

    private fun updateWord(data: WordModel) = with(binding) {
        tvSmallTitle.text = data.question.parseAsHtml()
        tvTitle.text = data.originalWord.parseAsHtml()
        tvTitle.isGone = data.originalWord.isBlank()
        fabLike.showSaved(data.isSaved)
        tapToContinue.setWaiting(false)
        scrollView.scrollTo(0, 0)
        mAdapter?.submitList(data.translatedWords) { isAnswered = false }
        speakQuestion(data)
    }

    override fun onResume() {
        super.onResume()
        viewModel.isPaused = isDialogOpen
    }

    override fun onPause() {
        super.onPause()
        viewModel.isPaused = true
    }

    override fun clear() {
        mAdapter = null
    }

    private companion object {
        const val HURRY_SECONDS = 10
        const val MINUTE = 60

        // In dp
        const val MIN_HEIGHT = 760
    }
}
