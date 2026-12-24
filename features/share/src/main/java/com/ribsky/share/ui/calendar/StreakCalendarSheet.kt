package com.ribsky.share.ui.calendar

import android.widget.ImageButton
import androidx.core.view.isGone
import com.ribsky.analytics.Analytics
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.ui.streak.StreakDaysView
import com.ribsky.common.ui.streak.formatFreezeOffer
import com.ribsky.common.ui.streak.show
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.core.utils.DateUtils
import com.ribsky.domain.repository.StreakRepository
import com.ribsky.navigation.features.ShopNavigation
import com.ribsky.navigation.features.ShopSource
import com.ribsky.navigation.features.offer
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
        freezeCard.show(viewModel.freezesLeft, viewModel.freezesLimit, StreakRepository.PREMIUM_FREEZES)
        premium.root.isGone = viewModel.isSub
        premium.tvOffer.text = StreakRepository.PREMIUM_FREEZES.formatFreezeOffer()
        premium.root.onTap {
            shopNavigation.offer(this@StreakCalendarSheet, viewModel, ShopSource.CALENDAR)
            dismiss()
        }
        btnNext.onTap { dismiss() }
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

    companion object {
        const val TAG = "StreakCalendarSheet"
        private const val DISABLED_ALPHA = 0.3f
    }
}
