package com.ribsky.domain.repository

import com.ribsky.domain.model.mistake.MistakesModel

interface MistakesRepository {

    /** The mistakes of the newest test or lesson, null when there are none or they are too old. */
    fun getLast(): MistakesModel?

    /** Replaces the mistakes of the last test or of the last lesson. */
    fun save(mistakes: MistakesModel)

    /** These tasks are explained, there is no need to offer them again. */
    fun remove(tasks: Collection<String>)
}
