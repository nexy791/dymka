package com.ribsky.share.ui.share

import androidx.core.content.IntentCompat
import androidx.core.view.doOnLayout
import androidx.core.view.isGone
import androidx.core.view.isVisible
import com.ribsky.analytics.Analytics
import com.ribsky.common.utils.ext.AlertsExt.Companion.showAlert
import com.ribsky.common.utils.ext.AnimExt.Companion.countUp
import com.ribsky.common.utils.ext.AnimExt.Companion.finishCount
import com.ribsky.common.utils.ext.AnimExt.Companion.popIn
import com.ribsky.common.utils.ext.AnimExt.Companion.resetMotion
import com.ribsky.common.utils.ext.TapExt.Companion.onBackTap
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.widget.StreakWidgetManager
import com.ribsky.domain.repository.StreakRepository
import com.ribsky.navigation.features.ShareStreakNavigation
import com.ribsky.share.databinding.ActivityShareStreakBinding
import com.ribsky.share.ui.base.BaseShareActivity
import dev.chrisbanes.insetter.applyInsetter
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class ShareStreakActivity :
    BaseShareActivity<ShareStreakViewModel, ActivityShareStreakBinding>(
        ActivityShareStreakBinding::inflate
    ) {

    override val viewModel: ShareStreakViewModel by viewModel()

    private val streakWidgetManager: StreakWidgetManager by inject()

    private val streak by lazy {
        IntentCompat.getParcelableExtra(
            intent,
            ShareStreakNavigation.KEY_SHARE_STREAK,
            ShareStreakNavigation.Params::class.java
        )!!
    }

    override fun initView() {
        Analytics.logEvent(Analytics.Event.STREAK_OPEN)
        initInsets()
        initToolbar()
        initFreezes()
        initBtns()
        initMotion()
    }

    private fun initMotion() = with(binding) {
        tvDescription.countUp(streak.count, delay = 200)
        // The cat stands in the corner of the card, so it grows from there
        imageView113.doOnLayout {
            it.pivotX = it.width.toFloat()
            it.pivotY = it.height.toFloat()
        }
        imageView113.popIn(100)
    }

    // The bar colour comes from the views: statusBarColor is ignored since Android 15
    private fun initInsets() = with(binding) {
        // On a low screen the card has room only for the number
        container.addOnLayoutChangeListener { v, _, _, _, _, _, _, _, _ ->
            v.post { tvDesc.isGone = v.height < 260 * resources.displayMetrics.density }
        }
        appBarLayout.applyInsetter { type(statusBars = true) { padding() } }
        linearLayoutCompat.applyInsetter { type(navigationBars = true) { padding() } }
    }

    private fun initToolbar() = with(binding) {
        toolBar.onBackTap {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun initFreezes() = with(viewModel) {
        val left = "Пропущений день не спалить серію: залишилось заморозок $freezesLeft з $freezesLimit на тиждень"
        val offer = if (isSub) "" else ", з Преміумом — ${StreakRepository.PREMIUM_FREEZES}"
        binding.tvFreezes.text = "❄️ $left$offer"
    }

    override fun onResume() {
        super.onResume()
        updateWidgetOffer()
    }

    // On a short screen the offer takes the place of the hint, otherwise the streak picture gets too small
    private fun updateWidgetOffer() = with(binding) {
        val isAddAllowed = streakWidgetManager.isAddAllowed()
        containerWidget.isVisible = isAddAllowed
        materialTextView.isGone =
            isAddAllowed && resources.configuration.screenHeightDp < SHORT_SCREEN_HEIGHT
    }

    private fun initBtns() = with(binding) {
        btnWidget.onTap {
            Analytics.logEvent(Analytics.Event.STREAK_WIDGET_ADD)
            streakWidgetManager.add(streak.count, streak.isDone)
        }
        btnNext.onTap {
            // The picture is made from this screen, it needs the final number
            tvDescription.finishCount()
            imageView113.resetMotion()
            share(imageContainer, Analytics.Event.SHARE_STREAK)
        }
        btnMore.apply {
            onTap {
                if (streak.isDone) {
                    showAlert(
                        title = "Все супер!",
                        message = "Ти зберігаєш свою серію. Пропущений день її заморозить, але коли заморозки закінчаться, вона зникне 😔",
                        positiveButton = "Добре",
                        positiveAction = {},
                        negativeButton = "Закрити",
                        negativeAction = {}
                    )
                } else {
                    showAlert(
                        title = if (viewModel.isFrozen) "Серію заморожено ❄️" else "Ще не пізно!",
                        message = if (viewModel.isFrozen) {
                            "День пропущено, але серія жива. Виконай завдання сьогодні, щоб її продовжити 😎"
                        } else {
                            "Ти можеш виконати завдання і зберегти свою серію 😎"
                        },
                        positiveButton = "Добре",
                        positiveAction = {},
                        negativeButton = "Закрити",
                        negativeAction = {}
                    )
                }
            }
            text = when {
                streak.isDone -> "Сьогодні виконано ✅"
                viewModel.isFrozen -> "Серію заморожено ❄️"
                else -> "Сьогодні не виконано ❎"
            }
        }
    }

    override fun initObs() = with(viewModel) {}

    private companion object {
        const val SHORT_SCREEN_HEIGHT = 720
    }
}
