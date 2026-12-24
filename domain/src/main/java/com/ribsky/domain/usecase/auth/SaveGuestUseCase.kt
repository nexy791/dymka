package com.ribsky.domain.usecase.auth

import com.ribsky.domain.repository.AuthRepository

interface SaveGuestUseCase {

    suspend fun invoke(token: String): Result<Unit>
}

class SaveGuestUseCaseImpl(
    private val authRepository: AuthRepository,
) : SaveGuestUseCase {

    override suspend fun invoke(token: String): Result<Unit> = authRepository.saveGuest(token)
}
