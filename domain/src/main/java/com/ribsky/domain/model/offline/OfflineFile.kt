package com.ribsky.domain.model.offline

/** @param content the link to the file on the server */
data class OfflineFile(
    val id: String,
    val content: String,
    val type: Type,
) {
    enum class Type { LESSON, TEST, STRESS }
}
