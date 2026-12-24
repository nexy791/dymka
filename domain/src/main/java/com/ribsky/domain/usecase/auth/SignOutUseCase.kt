package com.ribsky.domain.usecase.auth

import com.ribsky.domain.repository.AuthRepository
import com.ribsky.domain.usecase.user.SyncUserUseCase

interface SignOutUseCase {
    /** Fails, and keeps the user signed in, if the progress could not be saved online. */
    suspend fun invoke(isWithoutSaving: Boolean = false): Result<Unit>
}

class SignOutUseCaseImpl(
    private val authRepository: AuthRepository,
    private val syncUserUseCase: SyncUserUseCase,
) : SignOutUseCase {
    override suspend fun invoke(isWithoutSaving: Boolean): Result<Unit> {
        // The next sign-in replaces the local progress with the online one
        if (!isWithoutSaving) {
            syncUserUseCase.invoke().onFailure { return Result.failure(it) }
        }
        authRepository.signOut()
        return Result.success(Unit)
    }
}
