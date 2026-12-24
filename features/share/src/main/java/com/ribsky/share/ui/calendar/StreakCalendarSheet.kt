package com.ribsky.share.ui.calendar

import android.widget.ImageButton
import androidx.core.view.isGone
import com.ribsky.analytics.Analytics
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.ui.streak.StreakDaysView
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.core.utils.DateUtils
import com.ribsky.domain.repository.StreakRepository
import com.ribsky.navigation.features.ShopNavigation
import com.ribsky.share.databinding.DialogStreakCalendarBinding
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class StreakCalendarSheet :
    BaseSheet<DialogStreakCalendarBinding>(DialogStreakCalendarBinding::inflate) {

    private val viewModel: StreakCalendarViewModel by viewModel()

    private val shopNavigation: ShopNavigation by inject()

    override fun initViews(): Unit = with(binding) {
        if (viewModel.monthsAgo == 0) Analytics.logEvent(Analytics.Event.STREAK_CALENDAR_OPEN)
        btnOlder.onTap {
            viewModel.showOlder()
            showMonth()
        }
        btnNewer.onTap {
            viewModel.showNewer()
            showMonth()
        }
        btnPremium.isGone = viewModel.isSub
        btnPremium.onTap {
            Analytics.logEvent(Analytics.Event.PREMIUM_FROM_CALENDAR)
            shopNavigation.navigate(
                requireContext(),
                ShopNavigation.Params(Analytics.Event.PREMIUM_BUY_FROM_CALENDAR)
            )
            dismiss()
        }
        btnNext.onTap { dismiss() }
        tvFreezes.text = getFreezesText()
        showMonth()
    }

    private fun showMonth() = with(binding) {
        daysView.showMonth(viewModel.history, viewModel.monthsAgo)
        tvMonth.text = DateUtils.formatDateByPattern(
            "LLLL yyyy", StreakDaysView.getMonth(viewModel.monthsAgo).timeInMillis
        )?.replaceFirstChar { it.uppercase() }
        tvSummary.text = daysView.contentDescription
        btnOlder.setShown(viewModel.hasOlder)
        btnNewer.setShown(viewModel.hasNewer)
    }

    // The place of the arrow stays, so the name of the month does not move
    private fun ImageButton.setShown(isShown: Boolean) {
        isEnabled = isShown
        alpha = if (isShown) 1f else DISABLED_ALPHA
    }

    private fun getFreezesText(): String = with(viewModel) {
        val offer =
            if (isSub) "" else " З Преміумом їх ${StreakRepository.PREMIUM_FREEZES}."
        "Коли день пропущено, вона вмикається сама, і серія не згорає. " +
            "Заморозок на тиждень: $freezesLimit, зараз залишилось $freezesLeft.$offer"
    }

    override fun initObserves() {}

    override fun clear() {}

    companion object {
        const val TAG = "StreakCalendarSheet"
        private const val DISABLED_ALPHA = 0.3f
    }
}
