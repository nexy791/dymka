package com.ribsky.share.ui.calendar

import com.ribsky.billing.manager.SubManager
import com.ribsky.common.base.BaseViewModel
import com.ribsky.common.ui.streak.StreakDaysView
import com.ribsky.core.utils.DateUtils
import com.ribsky.domain.usecase.config.GetDiscountUseCase
import com.ribsky.domain.usecase.streak.StreakFreezeInteractor

class StreakCalendarViewModel(
    subManager: SubManager,
    getDiscountUseCase: GetDiscountUseCase,
    private val streakFreezeInteractor: StreakFreezeInteractor,
) : BaseViewModel(subManager, getDiscountUseCase) {

    val history = streakFreezeInteractor.getHistory()

    val freezesLeft: Int get() = streakFreezeInteractor.getFreezesLeft()

    val freezesLimit: Int get() = streakFreezeInteractor.getFreezesLimit()

    var monthsAgo = 0
        private set

    private val firstDay = (history.done + history.frozen).maxOrNull() ?: 0

    /** The calendar starts with the month of the first known day. */
    val hasOlder: Boolean
        get() = DateUtils.getDaysAgo(StreakDaysView.getMonth(monthsAgo).timeInMillis) < firstDay

    val hasNewer: Boolean get() = monthsAgo > 0

    fun showOlder() {
        if (hasOlder) monthsAgo++
    }

    fun showNewer() {
        if (hasNewer) monthsAgo--
    }
}
