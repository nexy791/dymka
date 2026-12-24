package com.ribsky.test.model

import com.ribsky.domain.model.word.BaseWordModel

class WordModel(
    override val id: String,
    override val originalWord: String,
    override val question: String,
    override val translatedWords: List<BaseWordModel.PickModel>,
    var isSaved: Boolean,
) : BaseWordModel {
    constructor(id: BaseWordModel) : this(
        id = id.id,
        originalWord = id.originalWord,
        question = id.question,
        translatedWords = id.translatedWords,
        isSaved = false
    )

    /**
     * Every question gets its own answers: the cards store in them that the result is already shown,
     * so a word that comes up again would otherwise open with its answers revealed.
     */
    fun toQuestion(isSaved: Boolean) = WordModel(
        id = id,
        originalWord = originalWord,
        question = question,
        translatedWords = translatedWords.map { PickModel(it.name, it.correct) }.shuffled(),
        isSaved = isSaved
    )

    private class PickModel(
        override val name: String,
        override val correct: Boolean,
        override var isShown: Boolean = false,
    ) : BaseWordModel.PickModel
}
