package com.ribsky.share.ui.share

import androidx.lifecycle.ViewModel
import com.ribsky.domain.usecase.notification.NotificationInteractor
import com.ribsky.domain.usecase.streak.GetTodayAnswersUseCase
import com.ribsky.domain.usecase.streak.StreakFreezeInteractor

class ShareStreakViewModel(
    private val streakFreezeInteractor: StreakFreezeInteractor,
    private val getTodayAnswersUseCase: GetTodayAnswersUseCase,
    private val notificationInteractor: NotificationInteractor,
) : ViewModel() {

    val answers: Int get() = getTodayAnswersUseCase.invoke()

    val freezesLeft: Int get() = streakFreezeInteractor.getFreezesLeft()

    val freezesLimit: Int get() = streakFreezeInteractor.getFreezesLimit()

    val isReminderOn: Boolean get() = notificationInteractor.isReminderOn()

    fun turnReminderOn() = notificationInteractor.setReminderOn(true)
}
