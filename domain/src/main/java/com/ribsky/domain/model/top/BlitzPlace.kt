package com.ribsky.domain.model.top

/**
 * The own place in the ranking of the blitz.
 *
 * @param place null when it is below the shown ranking
 * @param nextPlace the place that [missing] more right answers in one round bring, null on the first one
 */
data class BlitzPlace(
    val place: Int?,
    val nextPlace: Int?,
    val missing: Int,
    val image: String,
)
