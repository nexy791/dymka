package com.ribsky.game.manager

import com.ribsky.domain.model.word.BaseWordModel
import com.ribsky.game.model.MatchState
import com.ribsky.game.model.MatchState.PlayerState
import com.ribsky.game.model.MatchState.Stage
import com.ribsky.game.model.Player
import com.ribsky.game.model.QuestionModel

/**
 * Rules of the match on one phone: both players see the same question, the first correct answer
 * takes the point. A wrong answer blocks the player until the next question.
 */
class MatchManager(words: List<BaseWordModel>) {

    private val words = words.filter { word ->
        word.translatedWords.size > 1 && word.translatedWords.any { it.correct }
    }

    private var questions: List<BaseWordModel> = emptyList()
    private var lastAnswerId = 0

    var state = MatchState()
        private set

    val hasQuestions: Boolean get() = words.isNotEmpty()

    /** Returns true when both players are ready. */
    fun setReady(player: Player): Boolean {
        if (state.stage != Stage.READY) return false
        state = state.update(player) { copy(isReady = true) }
        return state.first.isReady && state.second.isReady
    }

    fun startCountdown() {
        questions = words.shuffled().take(QUESTIONS_COUNT)
        state = MatchState(stage = Stage.COUNTDOWN, questionsCount = questions.size)
    }

    /** Returns false when there are no more questions. */
    fun nextQuestion(): Boolean {
        val word = questions.getOrNull(state.questionNumber) ?: return false
        state = state.copy(
            stage = Stage.QUESTION,
            question = word.toQuestion(),
            questionNumber = state.questionNumber + 1,
            first = PlayerState(score = state.first.score),
            second = PlayerState(score = state.second.score)
        )
        return true
    }

    /** Returns null when the player cannot answer now. */
    fun answer(player: Player, answerId: Int): Boolean? {
        if (state.stage != Stage.QUESTION || state[player].pickedAnswerId != null) return null
        val answer = state.question?.answers?.find { it.id == answerId } ?: return null

        state = state.update(player) {
            copy(
                score = if (answer.isCorrect) score + 1 else score,
                pickedAnswerId = answerId
            )
        }
        if (answer.isCorrect || state[player.opponent].pickedAnswerId != null) finishQuestion()
        return answer.isCorrect
    }

    fun finishQuestion() {
        state = state.copy(stage = Stage.ANSWER)
    }

    fun finishMatch() {
        state = state.copy(
            stage = Stage.READY,
            question = null,
            first = PlayerState(score = state.first.score),
            second = PlayerState(score = state.second.score)
        )
    }

    private fun BaseWordModel.toQuestion() = QuestionModel(
        question = question,
        word = originalWord,
        answers = translatedWords.shuffled().map {
            QuestionModel.AnswerModel(id = ++lastAnswerId, name = it.name, isCorrect = it.correct)
        }
    )

    companion object {
        const val QUESTIONS_COUNT = 10
    }
}
