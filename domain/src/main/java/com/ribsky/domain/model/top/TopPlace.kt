package com.ribsky.domain.model.top

/** So many people are in every ranking, functions/ranking.js finds as many. */
const val TOP_PLACES = 150

/** [oldPlace] is null when it was too low to be known. */
data class TopPlace(
    val place: Int,
    val oldPlace: Int?,
)
