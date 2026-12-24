package com.ribsky.game.model

enum class Player {
    FIRST, SECOND;

    val opponent: Player
        get() = when (this) {
            FIRST -> SECOND
            SECOND -> FIRST
        }
}
