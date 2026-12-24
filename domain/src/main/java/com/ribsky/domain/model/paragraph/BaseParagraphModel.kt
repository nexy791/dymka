package com.ribsky.domain.model.paragraph

interface BaseParagraphModel {

    val id: String
    val sort: Int
    val description: String
    val image: String
    val name: String
    var percent: Float
    var isEmpty: Boolean

    /** How many stars of the previous topic open this one and how many of them the user has. */
    var stars: Int
    var starsHave: Int
    var isEnoughStars: Boolean

    /** The stars of the lessons of this topic. */
    var ownStars: Int
    var ownStarsTotal: Int
}
