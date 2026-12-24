package com.ribsky.game.model

data class MatchState(
    val stage: Stage = Stage.READY,
    val question: QuestionModel? = null,
    val questionNumber: Int = 0,
    val questionsCount: Int = 0,
    val first: PlayerState = PlayerState(),
    val second: PlayerState = PlayerState(),
) {

    enum class Stage {
        /** Before the first match and after every match: waiting until both players press the button. */
        READY,
        COUNTDOWN,
        QUESTION,

        /** The question is over, the right answer is on the screen. */
        ANSWER,
    }

    data class PlayerState(
        val score: Int = 0,
        val isReady: Boolean = false,
        val pickedAnswerId: Int? = null,
    )

    val isFinished: Boolean get() = stage == Stage.READY && questionNumber > 0

    operator fun get(player: Player): PlayerState = when (player) {
        Player.FIRST -> first
        Player.SECOND -> second
    }

    fun update(player: Player, block: PlayerState.() -> PlayerState): MatchState = when (player) {
        Player.FIRST -> copy(first = first.block())
        Player.SECOND -> copy(second = second.block())
    }

    /** The player who answered the current question correctly. */
    val questionWinner: Player?
        get() = Player.entries.firstOrNull { player ->
            question?.answers?.any { it.id == this[player].pickedAnswerId && it.isCorrect } == true
        }
}
