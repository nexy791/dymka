package com.ribsky.data.model

import com.squareup.moshi.JsonClass

/** @param time when the test or the lesson was finished */
@JsonClass(generateAdapter = true)
class MistakesApiModel(
    val name: String,
    val time: Long,
    val mistakes: List<MistakeApiModel>,
)

@JsonClass(generateAdapter = true)
class MistakeApiModel(
    val task: String,
    val picked: String,
    val correct: String,
)
