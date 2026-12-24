package com.ribsky.domain.usecase.auth

import com.ribsky.domain.repository.AuthRepository

interface IsGuestUseCase {

    fun invoke(): Boolean
}

class IsGuestUseCaseImpl(
    private val authRepository: AuthRepository,
) : IsGuestUseCase {

    override fun invoke(): Boolean = authRepository.isGuest
}
