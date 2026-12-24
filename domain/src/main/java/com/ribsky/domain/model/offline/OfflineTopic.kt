package com.ribsky.domain.model.offline

data class OfflineTopic(
    /** The user wants to have the topic without the internet. */
    val isOn: Boolean,
    val isLoading: Boolean,
    /** The ids of the lessons that are already on the phone. */
    val lessons: Set<String>,
    /** All the lessons of the topic that the user may open. */
    val count: Int,
    /** The topic has lessons that need the subscription. They are not downloaded. */
    val hasClosed: Boolean = false,
) {
    val isReady get() = isOn && lessons.size >= count
}
