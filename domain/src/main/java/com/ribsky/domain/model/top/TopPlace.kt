package com.ribsky.domain.model.top

/** [oldPlace] is null when it was too low to be known. */
data class TopPlace(
    val place: Int,
    val oldPlace: Int?,
)
