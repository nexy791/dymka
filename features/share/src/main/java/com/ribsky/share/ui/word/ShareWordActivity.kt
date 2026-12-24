package com.ribsky.share.ui.word

import androidx.core.text.parseAsHtml
import androidx.core.view.isVisible
import com.ribsky.analytics.Analytics
import com.ribsky.common.utils.ext.TapExt.Companion.onBackTap
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.observeResource
import com.ribsky.common.utils.widget.WordWidgetManager
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorAndFinish
import com.ribsky.domain.model.best.BaseBestWordModel
import com.ribsky.navigation.features.ShareWordNavigation.Companion.KEY_IS_DAY_WORD
import com.ribsky.navigation.features.ShareWordNavigation.Companion.KEY_SHARE_WORD
import com.ribsky.share.databinding.ActivityShareBinding
import com.ribsky.share.ui.base.BaseShareActivity
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class ShareWordActivity :
    BaseShareActivity<ShareWordViewModel, ActivityShareBinding>(
        ActivityShareBinding::inflate
    ) {

    private val wordId by lazy {
        intent.extras!!.getInt(KEY_SHARE_WORD)
    }

    override val viewModel: ShareWordViewModel by viewModel()

    private val wordWidgetManager: WordWidgetManager by inject()

    override fun initView() {
        initToolbar()
        initBtns()
    }

    private fun initToolbar() = with(binding) {
        if (intent.getBooleanExtra(KEY_IS_DAY_WORD, false)) toolBar.title = "Слово дня"
        toolBar.onBackTap {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun initBtns() = with(binding) {
        btnNext.onTap {
            share(imageContainer, Analytics.Event.SHARE_WORDS)
        }
        btnWidget.onTap {
            Analytics.logEvent(Analytics.Event.WORD_WIDGET_ADD)
            wordWidgetManager.add()
        }
    }

    // The widget may have been added since the last look
    override fun onResume() {
        super.onResume()
        binding.btnWidget.isVisible = wordWidgetManager.isAddAllowed()
    }

    private fun showLoading() {
    }

    private fun showSuccess(word: BaseBestWordModel) = with(binding) {
        tvTitle.text = word.title.parseAsHtml()
        tvDescription.text = word.description.parseAsHtml()
    }

    override fun initObs() = with(viewModel) {
        getBestWord(wordId)
        getBestWord.observeResource(
            this@ShareWordActivity,
            onLoading = ::showLoading,
            onError = { showErrorAndFinish(it) { getBestWord(wordId) } }
        ) {
            showSuccess(it)
        }
    }
}
