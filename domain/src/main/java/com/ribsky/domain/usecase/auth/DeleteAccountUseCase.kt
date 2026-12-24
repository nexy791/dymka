package com.ribsky.domain.usecase.auth

import com.ribsky.domain.repository.AuthRepository
import com.ribsky.domain.repository.ClearRepository
import com.ribsky.domain.repository.ModerationRepository
import com.ribsky.domain.repository.NotesRepository

interface DeleteAccountUseCase {

    suspend fun invoke(token: String?): Result<Unit>
}

class DeleteAccountUseCaseImpl(
    private val authRepository: AuthRepository,
    private val clearRepository: ClearRepository,
    private val notesRepository: NotesRepository,
    private val moderationRepository: ModerationRepository,
) : DeleteAccountUseCase {

    override suspend fun invoke(token: String?): Result<Unit> {
        val owner = authRepository.token.orEmpty()
        return authRepository.deleteAccount(token).onSuccess {
            // They exist only on the device, so an ordinary sign-out must keep them.
            notesRepository.deleteAll(owner)
            moderationRepository.unblockAll()
            clearRepository.clear()
        }
    }
}
