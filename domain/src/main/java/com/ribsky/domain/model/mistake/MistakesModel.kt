package com.ribsky.domain.model.mistake

/** The wrong answers of one finished test or lesson, the cat offers to explain them later. */
data class MistakesModel(
    val source: Source,
    val name: String,
    val mistakes: List<MistakeModel>,
) {
    enum class Source { TEST, LESSON }
}

data class MistakeModel(
    val task: String,
    val picked: String,
    val correct: String,
)
