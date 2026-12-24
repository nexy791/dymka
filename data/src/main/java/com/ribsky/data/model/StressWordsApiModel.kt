package com.ribsky.data.model

import com.squareup.moshi.JsonClass

/** The words in the file have a capital letter for the stressed vowel: «випАдок». */
@JsonClass(generateAdapter = true)
class StressWordsApiModel(
    val exam: List<String>,
    val extended: List<String> = emptyList(),
)
