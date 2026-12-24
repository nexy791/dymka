package com.ribsky.domain.usecase.mistakes

import com.ribsky.domain.model.mistake.MistakesModel
import com.ribsky.domain.repository.MistakesRepository

interface MistakesInteractor {
    fun getLast(): MistakesModel?
    fun save(mistakes: MistakesModel)
    fun remove(tasks: Collection<String>)
}

class MistakesInteractorImpl(
    private val mistakesRepository: MistakesRepository,
) : MistakesInteractor {

    override fun getLast(): MistakesModel? = mistakesRepository.getLast()

    override fun save(mistakes: MistakesModel) = mistakesRepository.save(mistakes)

    override fun remove(tasks: Collection<String>) = mistakesRepository.remove(tasks)
}
