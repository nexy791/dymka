package com.ribsky.article.ui

import android.os.Bundle
import androidx.activity.addCallback
import androidx.core.text.parseAsHtml
import androidx.core.view.isGone
import androidx.viewpager2.widget.ViewPager2
import com.redmadrobot.lib.sd.LoadingStateDelegate
import com.ribsky.analytics.Analytics
import com.ribsky.article.adapter.ArticleViewPager
import com.ribsky.article.databinding.ActivityArticleBinding
import com.ribsky.article.factory.ArticleFactory
import com.ribsky.common.base.BaseActivity
import com.ribsky.common.utils.Const
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.speak
import com.ribsky.common.utils.ext.ActionExt.Companion.sendEmail
import com.ribsky.common.utils.ext.AlertsExt.Companion.showExitAlert
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.copy
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.common.utils.ext.observeResource
import com.ribsky.common.utils.share.ShareImage
import com.ribsky.dialogs.base.ListDialog
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorAndFinish
import com.ribsky.dialogs.factory.message.MessageActionFactory
import com.ribsky.domain.model.article.slider.BaseSliderModel
import com.ribsky.navigation.features.ArticleNavigation
import dev.chrisbanes.insetter.applyInsetter
import org.koin.androidx.viewmodel.ext.android.viewModel

class ArticleActivity :
    BaseActivity<ArticleViewModel, ActivityArticleBinding>(ActivityArticleBinding::inflate) {

    override val viewModel: ArticleViewModel by viewModel()

    private var adapter: ArticleViewPager? = null

    private var state: LoadingStateDelegate? = null

    private var shareImage: ShareImage? = null

    private val args by lazy { intent.extras!! }
    private val articleId by lazy { args.getString(ArticleNavigation.KEY_ARTICLE_ID)!! }

    // The page to return to when the system creates the screen again
    private var savedPage = 0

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

    override fun initView(): Unit = with(binding) {
        Analytics.logEvent(Analytics.Event.START_ARTICLE)
        initState()
        setupViewPager()
        setupListeners()
        setupBackPressed()

        btnBack.applyInsetter { type(statusBars = true) { margin() } }
        indicator.applyInsetter { type(statusBars = true) { margin() } }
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
                    listOf(
                        ListDialog.Item("\uD83D\uDCE3 Поділитися") {
                            share()
                        },
                        ListDialog.Item("✏️ Скопіювати") {
                            val text =
                                viewModel.contentStatus.value?.data?.content?.getOrNull(pager.currentItem)?.text
                            copy(text?.parseAsHtml().toString())
                        },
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
            if (pager.currentItem < adapter!!.itemCount - 1) {
                pager.setCurrentItem(pager.currentItem + 1, true)
            } else {
                finish()
            }
        }
    }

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
            onError = { showErrorAndFinish(it) }
        ) {
            getContent(it.content)
        }
        contentStatus.observeResource(
            this@ArticleActivity,
            onLoading = { state?.showLoading() },
            onError = { showErrorAndFinish(it) }
        ) {
            updateStories(it)
        }
        binding.pager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                if (adapter!!.itemCount > 1) speak("Сторінка ${position + 1} з ${adapter!!.itemCount}")
                if (position == adapter!!.itemCount - 1) {
                    binding.btnNext.text = "Завершити"
                } else {
                    binding.btnNext.text = "Далі"
                }
            }
        })
    }

    private fun setupBackPressed() {
        onBackPressedDispatcher.addCallback(this) {
            showExitAlert(
                positiveAction = { finish() },
                negativeAction = { }
            )
        }
    }

    private fun updateStories(data: BaseSliderModel) {
        val content = data.content
        val fragments = content.mapNotNull { item -> ArticleFactory.createArticleFragment(item) }
        adapter?.setFragments(fragments)
        if (savedPage > 0) {
            binding.pager.setCurrentItem(savedPage, false)
            savedPage = 0
        }
        state?.showContent()
        binding.fabNav.isGone = false
    }

    override fun clear() {
        adapter = null
        state = null
        shareImage?.clear()
        shareImage = null
    }

    private companion object {
        const val KEY_PAGE = "KEY_PAGE"
    }
}
