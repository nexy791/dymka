package com.ribsky.top.ui.top

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ribsky.core.Event
import com.ribsky.domain.usecase.moderation.ModerationInteractor
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

class TopViewModel(moderationInteractor: ModerationInteractor) : ViewModel() {

    /** Somebody was blocked in the profile or unblocked in the settings, so the places have changed. */
    private val _blockedUsersEvent: Event<Unit> = Event()
    val blockedUsersEvent: LiveData<Unit> get() = _blockedUsersEvent

    init {
        viewModelScope.launch {
            moderationInteractor.blockedUsers.drop(1).collect { _blockedUsersEvent.value = Unit }
        }
    }
}
