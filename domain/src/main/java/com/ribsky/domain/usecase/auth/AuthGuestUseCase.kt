package com.ribsky.domain.usecase.auth

import com.ribsky.domain.repository.AuthRepository

interface AuthGuestUseCase {

    suspend fun invoke(): Result<Unit>
}

class AuthGuestUseCaseImpl(
    private val authRepository: AuthRepository,
) : AuthGuestUseCase {

    override suspend fun invoke(): Result<Unit> = authRepository.authGuest()
}
