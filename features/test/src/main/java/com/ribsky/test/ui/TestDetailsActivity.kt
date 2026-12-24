package com.ribsky.test.ui

import android.annotation.SuppressLint
import android.view.MotionEvent
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import androidx.activity.addCallback
import androidx.core.content.res.ResourcesCompat
import androidx.core.text.parseAsHtml
import androidx.core.view.doOnNextLayout
import androidx.core.view.isGone
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.transition.TransitionManager
import androidx.recyclerview.widget.RecyclerView.SimpleOnItemTouchListener
import com.google.firebase.storage.FirebaseStorage
import com.redmadrobot.lib.sd.LoadingStateDelegate
import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonFont
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.base.BaseActivity
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.speak
import com.ribsky.common.utils.ext.AlertsExt.Companion.showAlert
import com.ribsky.common.utils.ext.AlertsExt.Companion.showExitAlert
import com.ribsky.common.utils.ext.AlertsExt.Companion.showReportResult
import com.ribsky.common.utils.ext.AnimExt.Companion.pulse
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.TapExt.Companion.resultFeedback
import com.ribsky.common.utils.ext.ViewExt.Companion.animateChanges
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.common.utils.ext.ViewExt.Companion.snackbar
import com.ribsky.common.utils.ext.observeResource
import com.ribsky.common.utils.ext.showIcon
import com.ribsky.common.utils.sound.SoundHelper.playSound
import com.ribsky.dialogs.factory.bot.BotLimitFactory
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorAndFinish
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorDialog
import com.ribsky.domain.model.test.BaseTestModel
import com.ribsky.domain.model.word.BaseWordModel
import com.ribsky.domain.usecase.test.TestProgressInteractor
import com.ribsky.navigation.features.ShopNavigation
import com.ribsky.navigation.features.ShopSource
import com.ribsky.navigation.features.TestNavigation
import com.ribsky.navigation.features.open
import com.ribsky.navigation.features.show
import com.ribsky.test.R
import com.ribsky.test.adapter.test.TestAdapter
import com.ribsky.test.databinding.ActivityTestDetailsBinding
import com.ribsky.test.model.WordModel
import com.ribsky.test.ui.TestDetailsViewModel.Explanation
import com.ribsky.test.utils.AnimListener
import com.ribsky.test.utils.EmojiMapper
import com.ribsky.test.utils.createSaveLimitDialog
import com.ribsky.test.utils.finishWithResult
import com.ribsky.test.utils.show
import com.ribsky.test.utils.showSaved
import com.ribsky.test.utils.speakQuestion
import com.ribsky.test.utils.speakResult
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.java.KoinJavaComponent

class TestDetailsActivity :
    BaseActivity<TestDetailsViewModel, ActivityTestDetailsBinding>(
        ActivityTestDetailsBinding::inflate
    ) {

    override val viewModel: TestDetailsViewModel by viewModel()
    private val shopNavigation: ShopNavigation by inject()
    private val emojiMapper = EmojiMapper()

    private var state: LoadingStateDelegate? = null
    private val testId by lazy { intent.getStringExtra(TestNavigation.KEY_TEST_ID)!! }

    private val storage: FirebaseStorage by KoinJavaComponent.inject(FirebaseStorage::class.java)

    private var mAdapter: TestAdapter? = null
    private var isLoading = false

    @SuppressLint("ClickableViewAccessibility")
    override fun initView() {
        Analytics.logEvent(Analytics.Event.START_WORDS)
        initState()
        initAdapter()
        initRecyclerView()
        initBtns()
        initBackPressed()

        binding.tvScore.typeface = ResourcesCompat.getFont(this, commonFont.e_ukraine_bold)
        // The screen was recreated in the middle of the test
        if (viewModel.getScore() > 0) updateScore()
    }

    private fun initState() = with(binding) {
        state = LoadingStateDelegate(container, circularProgressBar).apply {
            root.animateChanges()
            showLoading()
        }
    }

    private fun initAdapter() {
        mAdapter = TestAdapter({ isLoading }) { answer, position ->
            isLoading = true
            binding.root.resultFeedback(answer.correct)
            if (answer.correct) {
                Analytics.logEvent(Analytics.Event.WORDS_ANSWER_CORRECT)
                viewModel.addScore()
                updateScore()
            } else {
                Analytics.logEvent(Analytics.Event.WORDS_ANSWER_INCORRECT)
                viewModel.addMistake(answer)
            }
            if (viewModel.isTrialOver) binding.btnNext.text = "Результат"
            speakResult(answer, mAdapter?.currentList.orEmpty())
            mAdapter?.showAll(position)
        }
    }

    private fun updateScore() {
        val score = viewModel.getScore()
        binding.tvScore.setText(score.toString(), true)
        binding.tvScore.contentDescription = score.toString()

        val emoji = emojiMapper.getEmoji(score)

        val animatorIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)

        val animatorOut = AnimationUtils.loadAnimation(this, R.anim.fade_out).apply {
            setAnimationListener(object : AnimListener() {
                override fun onAnimationEnd(animation: Animation?) {
                    if (this@TestDetailsActivity.isDestroyed) return
                    binding.tvScoreEmoji.text = emoji
                    binding.tvScoreEmoji.startAnimation(animatorIn)
                }
            })
        }

        binding.tvScoreEmoji.startAnimation(animatorOut)

    }

    private fun initRecyclerView() = with(binding.recyclerView) {
        layoutManager = LinearLayoutManager(this@TestDetailsActivity)
        adapter = mAdapter
        // The answers are replaced while the screen around them is animated, two animations at once crash the list
        itemAnimator = null
        addOnItemTouchListener(object : SimpleOnItemTouchListener() {
            override fun onInterceptTouchEvent(rv: RecyclerView, e: MotionEvent): Boolean =
                isLoading
        })
    }

    private fun initBtns() = with(binding) {
        btnNext.onTap {
            if (viewModel.isTrialOver) finishWithResult() else viewModel.generateNewWord()
        }
        explanation.btnExplain.onTap { viewModel.explain() }
        explanation.bubble.onTap { reportExplanation() }
        ivBack.onTap { onBackPressedDispatcher.onBackPressed() }

        btnPremium.apply {
            onTap { shopNavigation.open(this@TestDetailsActivity, ShopSource.MENU) }
            setPremium(viewModel.isSub)
        }
        fabLike.onTap(commonRaw.sound_pick) { likeTest() }
    }

    private fun likeTest() {
        if (!viewModel.canToggleWord) {
            showBottomSheetDialog(createSaveLimitDialog(shopNavigation))
        } else {
            val isSaved = viewModel.toggleWord()
            binding.fabLike.showSaved(isSaved)
            binding.fabLike.pulse(1.25f)
            if (isSaved) showSnackbar("Слово додано до обраних")
            else showSnackbar("Слово видалено з обраних")
        }
    }

    private fun reportExplanation() {
        val text = (viewModel.explanation.value as? Explanation.Text)?.text ?: return
        showAlert(
            title = "Поскаржитись на відповідь?",
            message = "Її створив AI, тому в ній може бути помилка. Надіслати відповідь нам на перевірку?",
            positiveButton = "Поскаржитись",
            positiveAction = { viewModel.reportExplanation(text) },
            negativeButton = "Скасувати",
            negativeAction = {}
        )
    }

    private fun updateExplanation(explanation: Explanation?) = with(binding) {
        if (explanation is Explanation.Limit) {
            showBotLimit()
            viewModel.onLimitShown()
            return@with
        }
        // The question itself comes with its own movement
        if (explanation != null) root.animateChanges()
        this.explanation.show(explanation)
        if (explanation is Explanation.Text) {
            playSound(commonRaw.sound_message)
            speak(this.explanation.tvWords.text)
        }
        if (explanation != null) scrollView.doOnNextLayout { showEndOfCard() }
    }

    /** On a small screen the words of the cat and the button are below the edge. */
    private fun showEndOfCard() = with(binding) {
        if (materialCardView.bottom <= scrollView.height) return@with
        scrollView.post {
            // While the card grows, the scroll would stop at its old edge
            TransitionManager.endTransitions(root)
            scrollView.smoothScrollTo(0, materialCardView.bottom)
        }
    }

    private fun showBotLimit() {
        Analytics.logEvent(
            if (viewModel.isSub) Analytics.Event.BOT_LIMIT_PREM else Analytics.Event.BOT_LIMIT_DEFAULT
        )
        showBottomSheetDialog(
            BotLimitFactory(
                daily = viewModel.dailyAnswers,
                left = 0,
                isPremium = viewModel.isSub,
                onPremium = { shopNavigation.open(this, ShopSource.BOT) }
            ).createDialog()
        )
    }

    private fun showSnackbar(message: String) = with(binding) {
        snackbar(title = "Обрані", message = message).apply {
            anchorView = cardTest
            show()
        }
    }

    @SuppressLint("Recycle")
    override fun initObs() = with(viewModel) {
        getProfile()
        userStatus.observeResource(
            this@TestDetailsActivity,
            onLoading = ::showLoading,
            onError = { showErrorAndFinish(it, ::getProfile) }
        ) {
            getTestInfo(testId)
        }
        testStatus.observeResource(
            this@TestDetailsActivity,
            onLoading = ::showLoading,
            onError = { showErrorAndFinish(it) { getTestInfo(testId) } }
        ) { test ->
            getContent(test)
            updateUi(test)
        }
        wordStatus.observeResource(
            this@TestDetailsActivity,
            onLoading = ::showLoading,
            onError = { showErrorDialog(it, contentRetry) { finishWithResult() } }
        ) {
            updateList(it)
        }
        explanation.observe(this@TestDetailsActivity) { updateExplanation(it) }
        reportStatus.observe(this@TestDetailsActivity) { report ->
            showReportResult(
                isSent = report.isSent,
                emailSubject = "dymka повідомити про проблему",
                emailText = "«${report.text}»",
                retry = { viewModel.reportExplanation(report.text) }
            )
        }
    }

    private fun showLoading() {
        binding.root.animateChanges()
        state?.showLoading()
    }

    private fun updateList(data: WordModel) = with(binding) {
        if (mAdapter?.currentList.isNullOrEmpty()) {
            root.animateChanges()
        }
        mAdapter?.submitList(data.translatedWords) {
            isLoading = viewModel.isAnswered
            state?.showContent()
            root.animateChanges()
            updateTitle(data)
            fabLike.showSaved(data.isSaved)
            btnNext.text = "Продовжити"
            scrollView.scrollTo(0, 0)
            updateDescription()
            speakQuestion(data)
        }
    }

    private fun updateDescription() {
        binding.tvDescriptionCard.text = viewModel.trialNumber
            ?.let { "Безкоштовно: запитання $it з ${TestProgressInteractor.TRIAL_SIZE}" }
            ?: viewModel.testStatus.value?.data?.description
    }

    private fun updateTitle(data: BaseWordModel) = with(binding) {
        tvSmallTitle.text = data.question.parseAsHtml()
        tvTitle.apply {
            text = data.originalWord.parseAsHtml()
            isGone = data.originalWord.isBlank()
        }
    }

    private fun updateUi(data: BaseTestModel) = with(binding) {
        root.animateChanges()
        cardTest.isGone = false
        tvTitleCard.text = data.title
        tvDescriptionCard.text = data.description
        data.showIcon(storage, tvIcon, image)
    }

    private fun initBackPressed() {
        onBackPressedDispatcher.addCallback(this) {
            showExitAlert(
                positiveAction = {
                    Analytics.logEvent(Analytics.Event.END_WORDS)
                    finishWithResult()
                },
                negativeAction = { }
            )
        }
    }

    private fun finishWithResult() = finishWithResult(viewModel.getResult())

    override fun clear() {
        binding.tvScoreEmoji.clearAnimation()
        state = null
        mAdapter = null
    }
}
