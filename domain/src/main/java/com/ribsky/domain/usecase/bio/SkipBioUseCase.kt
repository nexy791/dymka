package com.ribsky.domain.usecase.bio

import com.ribsky.domain.repository.BioRepository

interface SkipBioUseCase {

    fun invoke()

}

class SkipBioUseCaseImpl(
    private val bioRepository: BioRepository,
) : SkipBioUseCase {

    override fun invoke() {
        bioRepository.saveSkipped()
    }

}
