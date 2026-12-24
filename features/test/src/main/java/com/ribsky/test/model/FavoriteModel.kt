package com.ribsky.test.model

/** The words of the tests and the stresses are repeated in different ways, so each group has its own title. */
sealed class FavoriteModel {

    enum class Group { WORDS, STRESSES }

    data class Title(val group: Group, val isRepeatEnabled: Boolean) : FavoriteModel()

    /** @param stress position of the stressed vowel, only the stresses have it */
    data class Word(
        val id: String,
        val group: Group,
        val title: String,
        val question: String = "",
        val answer: String = "",
        val stress: Int? = null,
        val isSaved: Boolean = true,
    ) : FavoriteModel()
}
