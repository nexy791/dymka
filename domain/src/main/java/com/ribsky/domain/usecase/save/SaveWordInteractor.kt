package com.ribsky.domain.usecase.save

import com.ribsky.domain.repository.SaveRepository

interface SaveWordInteractor {

    fun isWordAdded(word: String): Boolean

    fun addWord(word: String)

    fun deleteWord(word: String)

    /** Returns true when the word is saved now. */
    fun toggleWord(word: String): Boolean

    fun getWordsIds(): List<String>

    /** How many words can be saved, null when there is no limit. */
    fun getLimit(): Int?

    /** False when a new word has no place. The words above the limit stay, any of them can be removed. */
    fun canToggleWord(word: String): Boolean
}

class SaveWordInteractorImpl(
    private val saveRepository: SaveRepository,
) : SaveWordInteractor {

    override fun isWordAdded(word: String): Boolean = saveRepository.isWordAdded(word)

    override fun addWord(word: String) {
        saveRepository.addWord(word)
    }

    override fun deleteWord(word: String) {
        saveRepository.deleteWord(word)
    }

    override fun toggleWord(word: String): Boolean {
        val isAdded = isWordAdded(word)
        if (isAdded) deleteWord(word) else addWord(word)
        return !isAdded
    }

    override fun getWordsIds(): List<String> = saveRepository.getWordsIds()

    override fun getLimit(): Int? = saveRepository.getLimit()

    override fun canToggleWord(word: String): Boolean {
        val limit = getLimit() ?: return true
        return isWordAdded(word) || getWordsIds().size < limit
    }
}
