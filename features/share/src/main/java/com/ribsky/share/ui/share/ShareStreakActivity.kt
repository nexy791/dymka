package com.ribsky.share.ui.share

import androidx.core.app.NotificationManagerCompat
import androidx.core.content.IntentCompat
import androidx.core.view.doOnLayout
import androidx.core.view.isGone
import androidx.core.view.isVisible
import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.ui.streak.show
import com.ribsky.common.utils.ext.AnimExt.Companion.countUp
import com.ribsky.common.utils.ext.AnimExt.Companion.finishCount
import com.ribsky.common.utils.ext.AnimExt.Companion.popIn
import com.ribsky.common.utils.ext.AnimExt.Companion.resetMotion
import com.ribsky.common.utils.ext.TapExt.Companion.onBackTap
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.widget.StreakWidgetManager
import com.ribsky.dialogs.factory.notification.ReminderOffer.Companion.allowNotifications
import com.ribsky.domain.repository.StreakRepository
import com.ribsky.navigation.features.MainNavigation
import com.ribsky.navigation.features.ShareStreakNavigation
import com.ribsky.share.databinding.ActivityShareStreakBinding
import com.ribsky.share.ui.base.BaseShareActivity
import com.ribsky.share.ui.calendar.StreakCalendarSheet
import dev.chrisbanes.insetter.applyInsetter
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class ShareStreakActivity :
    BaseShareActivity<ShareStreakViewModel, ActivityShareStreakBinding>(
        ActivityShareStreakBinding::inflate
    ) {

    override val viewModel: ShareStreakViewModel by viewModel()

    private val streakWidgetManager: StreakWidgetManager by inject()

    private val mainNavigation: MainNavigation by inject()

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
        initToday()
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
        containerToday.applyInsetter { type(navigationBars = true) { padding() } }
    }

    private fun initToolbar() = with(binding) {
        toolBar.onBackTap {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun initFreezes() = with(binding.freezeCard) {
        show(viewModel.freezesLeft, viewModel.freezesLimit, StreakRepository.PREMIUM_FREEZES)
        root.onTap { StreakCalendarSheet().show(supportFragmentManager, StreakCalendarSheet.TAG) }
    }

    override fun onResume() {
        super.onResume()
        updateOffers()
    }

    // On a short screen one offer takes the place of the hint, otherwise the streak picture gets too small.
    // The reminders come first: they keep the streak, the widget only shows it
    private fun updateOffers() = with(binding) {
        val isShortScreen = resources.configuration.screenHeightDp < SHORT_SCREEN_HEIGHT
        val isAllowed = NotificationManagerCompat.from(this@ShareStreakActivity).areNotificationsEnabled()
        containerReminder.isVisible = !viewModel.isReminderOn || !isAllowed
        containerWidget.isVisible =
            streakWidgetManager.isAddAllowed() && !(isShortScreen && containerReminder.isVisible)
        materialTextView.isGone = isShortScreen && (containerReminder.isVisible || containerWidget.isVisible)
    }

    private fun turnReminderOn() {
        Analytics.logEvent(Analytics.Event.STREAK_REMINDER_ON)
        viewModel.turnReminderOn()
        allowNotifications(::updateOffers)
    }

    private fun initBtns() = with(binding) {
        btnReminder.onTap { turnReminderOn() }
        btnWidget.onTap {
            Analytics.logEvent(Analytics.Event.STREAK_WIDGET_ADD)
            streakWidgetManager.add(streak.count, streak.isDone)
        }
        // What keeps the streak comes first, and after it is done there is something to share
        btnMain.text = if (streak.isDone) SHARE else "Виконати зараз"
        btnMain.setIconResource(
            if (streak.isDone) commonDrawable.ic_outline_share_24 else commonDrawable.ic_round_navigate_next_24
        )
        btnMain.onTap { if (streak.isDone) sharePicture() else startLesson() }
        btnSecond.text = if (streak.isDone) "Вчитися далі" else SHARE
        btnSecond.onTap { if (streak.isDone) startLesson() else sharePicture() }
    }

    private fun startLesson() {
        Analytics.logEvent(Analytics.Event.STREAK_LESSON_START)
        mainNavigation.navigate(this, MainNavigation.Params(MainNavigation.Type.NEXT_LESSON))
    }

    private fun sharePicture() = with(binding) {
        // The picture is made from this screen, it needs the final number
        tvDescription.finishCount()
        imageView113.resetMotion()
        share(imageContainer, Analytics.Event.SHARE_STREAK)
    }

    private fun initToday() = with(binding) {
        val answers = if (streak.isDone) StreakRepository.RIGHT_ANSWERS else viewModel.answers
        progressToday.max = StreakRepository.RIGHT_ANSWERS
        progressToday.progress = answers
        tvToday.text = if (streak.isDone) {
            "Виконано ✅"
        } else {
            "$answers з ${StreakRepository.RIGHT_ANSWERS} відповідей"
        }
    }

    private companion object {
        const val SHORT_SCREEN_HEIGHT = 720
        const val SHARE = "Поділитись"
    }
}
