package com.ribsky.share.ui.story

import com.ribsky.analytics.Analytics
import com.ribsky.common.utils.ext.ActionExt.Companion.sendEmail
import com.ribsky.common.utils.ext.AlertsExt.Companion.showAlert
import com.ribsky.common.utils.ext.TapExt.Companion.onBackTap
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.copy
import com.ribsky.share.databinding.ActivityShareStoryBinding
import com.ribsky.share.ui.base.BaseShareActivity
import dev.chrisbanes.insetter.applyInsetter
import org.koin.androidx.viewmodel.ext.android.viewModel

class ShareStoryActivity :
    BaseShareActivity<ShareStoryViewModel, ActivityShareStoryBinding>(
        ActivityShareStoryBinding::inflate
    ) {

    override val viewModel: ShareStoryViewModel by viewModel()

    override fun initView() {
        initInsets()
        initToolbar()
        initBtns()
    }

    // The bar colour comes from the views: statusBarColor is ignored since Android 15
    private fun initInsets() = with(binding) {
        appBarLayout.applyInsetter { type(statusBars = true) { padding() } }
        bottomPanel.applyInsetter { type(navigationBars = true) { padding() } }
    }

    private fun initToolbar() = with(binding) {
        toolBar.onBackTap {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun initBtns() = with(binding) {
        btnNext.onTap {
            share(imageContainer, Analytics.Event.SHARE_STORY)
            copy("@dymka.me")
        }
        btnMore.onTap {
            showAlert(
                title = "Інші способи",
                message = "Якщо в тебе немає Instagram, то можеш поділитись зі своїми друзями за допомогою інших соціальних мереж та надіслати скріншот на пошту",
                positiveButton = "Пошта",
                positiveAction = {
                    sendEmail(
                        subject = "Думка знижка",
                        text = "Привіт, я хочу отримати знижку на підписку в Думці, але у мене немає Instagram. Чи можна отримати знижку за скріншот?",
                    )
                },
                negativeButton = "Скасувати",
                negativeAction = {},
                cancelable = true
            )
        }
    }

    override fun initObs() = with(viewModel) {}
}
