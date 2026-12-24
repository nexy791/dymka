package com.ribsky.domain.usecase.config

import com.ribsky.domain.repository.ConfigRepository

interface OpenReviewAccessUseCase {

    suspend fun invoke(code: String): Result<Boolean>
}

class OpenReviewAccessUseCaseImpl(
    private val configRepository: ConfigRepository,
) : OpenReviewAccessUseCase {

    override suspend fun invoke(code: String): Result<Boolean> = configRepository.openReviewAccess(code)
}
