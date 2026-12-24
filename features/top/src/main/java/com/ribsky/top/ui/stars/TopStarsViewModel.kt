package com.ribsky.top.ui.stars

import com.ribsky.domain.usecase.time.GetLastTimeUseCase
import com.ribsky.domain.usecase.top.TopInteractor
import com.ribsky.domain.usecase.user.GetUserUseCase
import com.ribsky.top.model.TopModel
import com.ribsky.top.ui.base.BaseTopViewModel

class TopStarsViewModel(
    getUserUseCase: GetUserUseCase,
    getLastTimeUseCase: GetLastTimeUseCase,
    private val topInteractor: TopInteractor,
) : BaseTopViewModel(getUserUseCase, getLastTimeUseCase) {

    override val type: TopModel.ViewType = TopModel.ViewType.STARS

    override suspend fun loadTop() = topInteractor.loadUsersByStars()
}
