package com.ribsky.settings.ui.settings

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ribsky.billing.manager.SubManager
import com.ribsky.common.base.BaseViewModel
import com.ribsky.core.Event
import com.ribsky.domain.model.news.NewsTopic
import com.ribsky.domain.usecase.auth.IsGuestUseCase
import com.ribsky.domain.usecase.auth.SignOutUseCase
import com.ribsky.domain.usecase.config.GetDiscountUseCase
import com.ribsky.domain.usecase.config.OpenReviewAccessUseCase
import com.ribsky.domain.usecase.notification.NotificationInteractor
import com.ribsky.settings.model.NotificationsModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class SettingsViewModel(
    private val signOutUseCase: SignOutUseCase,
    private val isGuestUseCase: IsGuestUseCase,
    private val openReviewAccessUseCase: OpenReviewAccessUseCase,
    private val notificationInteractor: NotificationInteractor,
    subManager: SubManager,
    getDiscountUseCase: GetDiscountUseCase,
) : BaseViewModel(subManager, getDiscountUseCase) {

    private val _notifications = MutableLiveData(readNotifications())
    val notifications: LiveData<NotificationsModel> get() = _notifications

    private val _status: Event<Boolean> = Event()
    val status: LiveData<Boolean> get() = _status

    private val _signOutError: Event<Unit> = Event()
    val signOutError: LiveData<Unit> get() = _signOutError

    // True if the code is right, a failure if there is no connection
    private val _reviewAccess: Event<Result<Boolean>> = Event()
    val reviewAccess: LiveData<Result<Boolean>> get() = _reviewAccess

    private var signOutJob: Job? = null
    private var reviewJob: Job? = null

    val isGuest: Boolean get() = isGuestUseCase.invoke()

    private fun readNotifications() = NotificationsModel(
        isReminderOn = notificationInteractor.isReminderOn(),
        reminderTime = notificationInteractor.getReminderTime(),
        news = NewsTopic.entries.filter(notificationInteractor::isNewsOn).toSet()
    )

    fun setReminderOn(isOn: Boolean) {
        notificationInteractor.setReminderOn(isOn)
        updateNotifications()
    }

    fun setReminderTime(time: Int?) {
        notificationInteractor.setReminderTime(time)
        updateNotifications()
    }

    fun setNewsOn(topic: NewsTopic, isOn: Boolean) {
        notificationInteractor.setNewsOn(topic, isOn)
        updateNotifications()
    }

    /** The user can also forbid the notifications in the settings of the phone. */
    fun updateNotifications() {
        _notifications.value = readNotifications()
    }

    fun signOut(isWithoutSaving: Boolean = false) {
        if (signOutJob?.isActive == true) return
        signOutJob = viewModelScope.launch {
            val result = withTimeoutOrNull(SIGN_OUT_TIMEOUT) { signOutUseCase.invoke(isWithoutSaving) }
            if (result?.isSuccess == true) _status.value = true else _signOutError.value = Unit
        }
    }

    fun openReviewAccess(code: String) {
        if (reviewJob?.isActive == true) return
        reviewJob = viewModelScope.launch { _reviewAccess.value = openReviewAccessUseCase.invoke(code) }
    }

    private companion object {
        // Without a working connection Firebase does not answer for a long time
        const val SIGN_OUT_TIMEOUT = 10_000L
    }
}
