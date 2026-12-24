package com.ribsky.intro.ui.fragments.notifications

import androidx.lifecycle.ViewModel
import com.ribsky.domain.usecase.streak.StreakReminderInteractor

class IntroNotificationsViewModel(
    private val streakReminderInteractor: StreakReminderInteractor,
) : ViewModel() {

    /** Asked here, so the sheet after a lesson waits as long as after any other question. */
    fun onShown() {
        streakReminderInteractor.takeOffer()
    }
}
