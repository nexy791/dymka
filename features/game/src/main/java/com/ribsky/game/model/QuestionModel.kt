package com.ribsky.game.model

data class QuestionModel(
    val question: String,
    val word: String,
    val answers: List<AnswerModel>,
) {

    data class AnswerModel(
        /** Unique within the match, so that a card is never mistaken for a card of another question. */
        val id: Int,
        val name: String,
        val isCorrect: Boolean,
    )
}
