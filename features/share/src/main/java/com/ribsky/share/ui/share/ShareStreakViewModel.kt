package com.ribsky.share.ui.share

import androidx.lifecycle.ViewModel
import com.ribsky.billing.manager.SubManager
import com.ribsky.domain.usecase.streak.StreakFreezeInteractor

class ShareStreakViewModel(
    private val subManager: SubManager,
    private val streakFreezeInteractor: StreakFreezeInteractor,
) : ViewModel() {

    val isSub: Boolean get() = subManager.isSub()

    val isFrozen: Boolean get() = streakFreezeInteractor.isFrozen()

    val freezesLeft: Int get() = streakFreezeInteractor.getFreezesLeft()

    val freezesLimit: Int get() = streakFreezeInteractor.getFreezesLimit()
}
