package com.ribsky.article.ui

import android.os.Bundle
import android.os.SystemClock
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.ColorRes
import androidx.core.content.IntentCompat
import androidx.core.text.parseAsHtml
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.viewpager2.widget.ViewPager2
import com.redmadrobot.lib.sd.LoadingStateDelegate
import com.ribsky.analytics.Analytics
import com.ribsky.article.R
import com.ribsky.article.adapter.ArticleViewPager
import com.ribsky.article.databinding.ActivityArticleBinding
import com.ribsky.article.databinding.ItemEndingBinding
import com.ribsky.article.factory.ArticleFactory
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.base.BaseActivity
import com.ribsky.common.utils.Const
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenState
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.speak
import com.ribsky.common.utils.ext.ActionExt.Companion.openWifiSettings
import com.ribsky.common.utils.ext.ActionExt.Companion.sendEmail
import com.ribsky.common.utils.ext.AnimExt.Companion.pulse
import com.ribsky.common.utils.ext.ResourceExt.Companion.color
import com.ribsky.common.utils.ext.ResourceExt.Companion.toStateList
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.copy
import com.ribsky.common.utils.ext.ViewExt.Companion.formatSlides
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.common.utils.ext.observeResource
import com.ribsky.common.utils.internet.InternetManager
import com.ribsky.common.utils.share.ShareImage
import com.ribsky.dialogs.base.ListDialog
import com.ribsky.dialogs.factory.error.ConnectionErrorFactory
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorAndFinish
import com.ribsky.dialogs.factory.favorite.SaveLimitFactory
import com.ribsky.dialogs.factory.message.MessageActionFactory
import com.ribsky.dialogs.factory.streak.StreakPassedFactory
import com.ribsky.dialogs.factory.sub.SubPrompt.Companion.navigateSub
import com.ribsky.dialogs.factory.success.ResultMistake
import com.ribsky.dialogs.factory.success.ReviewAction
import com.ribsky.dialogs.factory.success.SuccessFactoryTest
import com.ribsky.domain.model.article.BaseArticleModel
import com.ribsky.domain.model.article.slider.BaseSliderModel
import com.ribsky.domain.model.test.BaseTestModel
import com.ribsky.navigation.features.ArticleNavigation
import com.ribsky.navigation.features.BotNavigation
import com.ribsky.navigation.features.FavoritesNavigation
import com.ribsky.navigation.features.ShareStreakNavigation
import com.ribsky.navigation.features.ShopNavigation
import com.ribsky.navigation.features.ShopSource
import com.ribsky.navigation.features.TestNavigation
import com.ribsky.navigation.features.open
import dev.chrisbanes.insetter.applyInsetter
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class ArticleActivity :
    BaseActivity<ArticleViewModel, ActivityArticleBinding>(ActivityArticleBinding::inflate) {

    override val viewModel: ArticleViewModel by viewModel()

    private val articleNavigation: ArticleNavigation by inject()
    private val testNavigation: TestNavigation by inject()
    private val shopNavigation: ShopNavigation by inject()
    private val botNavigation: BotNavigation by inject()
    private val shareStreakNavigation: ShareStreakNavigation by inject()
    private val favoritesNavigation: FavoritesNavigation by inject()
    private val internetManager: InternetManager by inject()

    private val testListener = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        val result = it.data?.let { data ->
            IntentCompat.getParcelableExtra(data, TestNavigation.KEY_TEST_RESULT, TestNavigation.Result::class.java)
        }
        if (it.resultCode == RESULT_OK && result != null) showTestResult(result)
    }

    private var adapter: ArticleViewPager? = null

    private var state: LoadingStateDelegate? = null

    private var shareImage: ShareImage? = null

    private val args by lazy { intent.extras!! }
    private val articleId by lazy { args.getString(ArticleNavigation.KEY_ARTICLE_ID)!! }

    // The page to return to when the system creates the screen again
    private var savedPage = 0
    private var pageTime = 0L

    /** How many slides wait for Premium, null when the whole article is open. */
    private var closedCount: Int? = null

    private val isLastPage get() = binding.pager.currentItem == adapter!!.itemCount - 1

    override fun onCreate(savedInstanceState: Bundle?) {
        savedPage = savedInstanceState?.getInt(KEY_PAGE) ?: 0
        super.onCreate(savedInstanceState)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        // Until the content is loaded the pager has no pages
        val isLoaded = adapter!!.itemCount > 0
        outState.putInt(KEY_PAGE, if (isLoaded) binding.pager.currentItem else savedPage)
    }

    override fun onResume() {
        super.onResume()
        // Premium was bought on the closed slide: the article goes on from it
        if (closedCount == null || !viewModel.isSub) return
        savedPage = binding.pager.currentItem
        viewModel.contentStatus.value?.data?.let(::updateStories)
    }

    override fun initView(): Unit = with(binding) {
        Analytics.logEvent(Analytics.Event.START_ARTICLE)
        initState()
        setupViewPager()
        setupListeners()

        btnBack.applyInsetter { type(statusBars = true) { margin() } }
        indicator.applyInsetter { type(statusBars = true) { margin() } }
        btnSave.applyInsetter { type(statusBars = true) { margin() } }
        fabNav.applyInsetter { type(navigationBars = true) { margin() } }

    }

    private fun initState() = with(binding) {
        state = LoadingStateDelegate(pager, circularProgressBar).apply {
            showLoading()
        }
        // The menu shares and copies the content, so it waits for it
        fabNav.isGone = true
    }

    private fun setupViewPager() = with(binding) {
        adapter = ArticleViewPager(this@ArticleActivity)
        pager.adapter = adapter
        binding.indicator.attachTo(binding.pager)
    }

    private fun setupListeners() = with(binding) {
        btnBack.onTap { finish() }
        fabNav.onTap {
            showBottomSheetDialog(
                MessageActionFactory(
                    listOfNotNull(
                        ListDialog.Item("\uD83D\uDCE3 Поділитися") {
                            share()
                        },
                        ListDialog.Item("✏️ Скопіювати") {
                            val text =
                                viewModel.contentStatus.value?.data?.content?.getOrNull(pager.currentItem)?.text
                            copy(text?.parseAsHtml().toString())
                        }.takeUnless { closedCount != null && isLastPage },
                        ListDialog.Item("\uD83D\uDC08 Підтримка") {
                            val id = viewModel.articleStatus.value?.data?.id
                            sendEmail(
                                subject = "dymka повідомити про проблему",
                                text = "Добірка #${id}\n\n"
                            )
                        }
                    )
                ).createDialog()
            )
        }
        btnNext.onTap {
            if (!isLastPage) {
                pager.setCurrentItem(pager.currentItem + 1, true)
            } else if (!isDoubleTap) {
                finish()
            }
        }
        btnSave.onTap {
            if (viewModel.canToggleSaved) toggleSaved()
            else showBottomSheetDialog(navigateSub(viewModel.discount) { shopNavigation.open(this@ArticleActivity, ShopSource.SAVED) })
        }
        endingTest.root.onEndTap { viewModel.endingStatus.value?.test?.let(::openTest) }
        endingArticle.root.onEndTap { viewModel.endingStatus.value?.next?.let(::openArticle) }
        btnPremium.onEndTap { shopNavigation.open(this@ArticleActivity, ShopSource.ARTICLE) }
        btnOther.onEndTap { finish() }
    }

    private fun toggleSaved() {
        val isSaved = viewModel.toggleSaved()
        if (isSaved) Analytics.logEvent(Analytics.Event.ARTICLE_SAVE)
        updateSaved(isSaved)
        binding.btnSave.pulse(1.2f)
    }

    // The buttons of the end come in the place of "Далі": its second tap must not open the next screen
    private val isDoubleTap get() = SystemClock.uptimeMillis() - pageTime < DOUBLE_TAP_TIME

    private fun View.onEndTap(action: () -> Unit) = onTap { if (!isDoubleTap) action() }

    private fun updateSaved(isSaved: Boolean) = with(binding.btnSave) {
        setImageResource(if (isSaved) commonDrawable.ic_round_favorite_24 else commonDrawable.ic_round_favorite_border_24)
        setSpokenState(if (isSaved) "Збережено" else null)
        contentDescription = if (isSaved) "Прибрати зі збережених" else "Зберегти добірку"
    }

    private fun showConnectionError() =
        showBottomSheetDialog(ConnectionErrorFactory({ openWifiSettings() }).createDialog())

    private fun openTest(test: BaseTestModel) {
        when {
            !internetManager.isOnline() && !viewModel.isFileExists(test.content) -> showConnectionError()
            !test.hasPrem || viewModel.isSub || viewModel.hasTrial(test) -> startTest(test)
            else -> showBottomSheetDialog(navigateSub(viewModel.discount) { shopNavigation.open(this, ShopSource.WORDS) })
        }
    }

    private fun startTest(test: BaseTestModel) {
        Analytics.logEvent(Analytics.Event.ARTICLE_TO_TEST)
        testNavigation.navigate(this, TestNavigation.Params(test.id), testListener)
    }

    private fun openArticle(article: BaseArticleModel) {
        if (!internetManager.isOnline() && !viewModel.isFileExists(article.content)) return showConnectionError()
        Analytics.logEvent(Analytics.Event.ARTICLE_TO_NEXT)
        articleNavigation.navigate(this, ArticleNavigation.Params(article.id))
        finish()
    }

    private fun showTestResult(result: TestNavigation.Result) {
        if (result.score == 0 && result.review == null) return
        // The passed streak is shown before the talk with the cat
        var next: () -> Unit = {}
        showBottomSheetDialog(SuccessFactoryTest(
            count = result.score,
            total = result.total,
            mistakes = result.review?.mistakes.orEmpty().map(::createMistake),
            review = result.review?.let { ReviewAction(it.mistakes.size, it.count) { next = { openReview(it) } } },
            onOpenTest = if (result.isTrialOver) {
                { next = { shopNavigation.open(this, ShopSource.TRIAL) } }
            } else {
                null
            }
        ) {
            if (result.isStreakPassed) {
                showBottomSheetDialog(StreakPassedFactory.create(viewModel.currentStreak, ::openStreak) { next() })
            } else {
                next()
            }
        }.createDialog())
    }

    private fun createMistake(mistake: BotNavigation.Mistake) = ResultMistake(
        question = mistake.question,
        answer = mistake.correct,
        isSaved = { mistake.wordId?.let(viewModel::isWordSaved) == true },
        onLike = mistake.wordId?.let { id ->
            { if (viewModel.canToggleWord(id)) viewModel.toggleWord(id) else showSaveLimit() }
        }
    )

    private fun showSaveLimit() = showBottomSheetDialog(
        SaveLimitFactory(
            onPremium = { shopNavigation.open(this, ShopSource.LIKE) },
            onRemove = { favoritesNavigation.openList(this) }
        ).createDialog()
    )

    private fun openReview(review: BotNavigation.Review) {
        Analytics.logEvent(Analytics.Event.BOT_OPEN_FROM_TEST)
        botNavigation.navigate(this, BotNavigation.Params(review = review))
    }

    private fun openStreak() = shareStreakNavigation.navigate(
        this,
        ShareStreakNavigation.Params(count = viewModel.currentStreak, isDone = true)
    )

    private fun share() {
        Analytics.logEvent(Analytics.Event.SHARE_ARTICLE)
        shareImage?.clear()
        shareImage = null
        shareImage = ShareImage
            .addContext(this@ArticleActivity)
            .addView(binding.pager)
            .addDescription(Const.TEXT_SHARE)
            .build()
        shareImage?.share()
    }

    override fun initObs() = with(viewModel) {
        getArticle(articleId)
        articleStatus.observeResource(
            this@ArticleActivity,
            onLoading = { state?.showLoading() },
            onError = { showErrorAndFinish(it) { getArticle(articleId) } }
        ) {
            getContent(it.content)
            updateSaved(isSaved)
        }
        endingStatus.observe(this@ArticleActivity) { updateButtons() }
        contentStatus.observeResource(
            this@ArticleActivity,
            onLoading = { state?.showLoading() },
            onError = { showErrorAndFinish(it) { getArticle(articleId) } }
        ) {
            updateStories(it)
        }
        binding.pager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                pageTime = SystemClock.uptimeMillis()
                val count = viewModel.contentStatus.value?.data?.content?.size ?: 0
                if (count > 1) speak("Сторінка ${position + 1} з $count" + if (isClosed(position)) ", вона у Преміумі" else "")
                onPage()
            }
        })
    }

    private fun isClosed(position: Int) = closedCount != null && position == adapter!!.itemCount - 1

    /** Also comes after the content: an article may have only one page. */
    private fun onPage() {
        if (adapter!!.itemCount == 0) return
        if (closedCount == null && isLastPage) {
            Analytics.logEvent(Analytics.Event.END_ARTICLE)
            viewModel.setRead()
        }
        if (isClosed(binding.pager.currentItem)) Analytics.logEvent(Analytics.Event.ARTICLE_CLOSED_SLIDE)
        updateButtons()
    }

    private fun updateButtons() = with(binding) {
        val isClosed = isLastPage && closedCount != null
        val ending = viewModel.endingStatus.value.takeIf { isLastPage && !isClosed }
        val isEnding = ending?.test != null || ending?.next != null
        cardEnding.isVisible = isEnding
        endingTest.show("📚", R.color.ending_test, "Тест до добірки", ending?.test?.title)
        endingArticle.show("📬", R.color.ending_article, "Наступна добірка", ending?.next?.name)
        endingDivider.isVisible = ending?.test != null && ending.next != null
        btnPremium.isVisible = isClosed
        btnPremium.text = "Ще ${closedCount?.formatSlides()} — у Преміумі ⭐"
        btnOther.isVisible = isClosed
        // The arrow on the top closes the article too
        btnNext.isVisible = !isClosed && !isEnding
        btnNext.text = if (isLastPage) "Завершити" else "Далі"
    }

    private fun ItemEndingBinding.show(emoji: String, @ColorRes color: Int, caption: String, title: String?) {
        root.isVisible = title != null
        tvIcon.text = emoji
        tvIcon.backgroundTintList = root.context.color(color).toStateList()
        tvCaption.text = caption
        tvTitle.text = title
    }

    private fun updateStories(data: BaseSliderModel) {
        val content = data.content
        val fragments = content.mapNotNull { item -> ArticleFactory.createArticleFragment(item) }
        closedCount = viewModel.getClosedCount(fragments.size)
        if (closedCount == null) {
            adapter?.setFragments(fragments)
        } else {
            val open = ArticleViewModel.OPEN_SLIDES
            adapter?.setFragments(fragments.take(open) + ArticleFactory.createClosedFragment(content.filterNotNull()[open]))
        }
        binding.indicator.closedCount = fragments.size - adapter!!.itemCount
        if (savedPage > 0) {
            binding.pager.setCurrentItem(savedPage, false)
            savedPage = 0
        }
        state?.showContent()
        binding.fabNav.isGone = false
        onPage()
    }

    override fun clear() {
        adapter = null
        state = null
        shareImage?.clear()
        shareImage = null
    }

    private companion object {
        const val KEY_PAGE = "KEY_PAGE"
        const val DOUBLE_TAP_TIME = 400L
    }
}
