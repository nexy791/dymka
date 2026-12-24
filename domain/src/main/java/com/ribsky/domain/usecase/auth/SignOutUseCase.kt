package com.ribsky.domain.usecase.auth

import com.ribsky.domain.exceptions.Exceptions
import com.ribsky.domain.repository.AuthRepository
import com.ribsky.domain.repository.NotesRepository
import com.ribsky.domain.usecase.user.SyncUserUseCase
import kotlinx.coroutines.withTimeoutOrNull

interface SignOutUseCase {
    /**
     * Fails, and keeps the user signed in, if the progress could not be saved online.
     * A guest account is deleted, so a guest stays signed in until the server has done it.
     */
    suspend fun invoke(isWithoutSaving: Boolean = false): Result<Unit>
}

class SignOutUseCaseImpl(
    private val authRepository: AuthRepository,
    private val syncUserUseCase: SyncUserUseCase,
    private val notesRepository: NotesRepository,
) : SignOutUseCase {
    override suspend fun invoke(isWithoutSaving: Boolean): Result<Unit> {
        val guest = authRepository.token.takeIf { authRepository.isGuest }
        return withTimeoutOrNull(if (guest != null) GUEST_TIMEOUT else TIMEOUT) {
            if (guest != null) deleteGuest(guest) else signOut(isWithoutSaving)
        } ?: Result.failure(Exceptions.NoInternetException())
    }

    private suspend fun signOut(isWithoutSaving: Boolean): Result<Unit> {
        // The next sign-in replaces the local progress with the online one
        if (!isWithoutSaving) {
            syncUserUseCase.invoke().onFailure { return Result.failure(it) }
        }
        authRepository.signOut()
        return Result.success(Unit)
    }

    // Nobody can come back to a guest account, so nothing of it may stay in the ranking and in the notes
    private suspend fun deleteGuest(uid: String): Result<Unit> = authRepository.deleteAccount(null).onSuccess {
        authRepository.signOut()
        notesRepository.deleteAll(uid)
    }

    private companion object {
        // Without a working connection Firebase does not answer for a long time
        const val TIMEOUT = 10_000L

        // The function may have to start first
        const val GUEST_TIMEOUT = 20_000L
    }
}
