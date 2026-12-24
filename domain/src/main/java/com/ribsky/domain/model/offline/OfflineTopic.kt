package com.ribsky.domain.model.offline

data class OfflineTopic(
    /** The user wants to have the topic without the internet. */
    val isOn: Boolean,
    val isLoading: Boolean,
    /** The ids of the lessons that are already on the phone. */
    val lessons: Set<String>,
    /** All the lessons of the topic. */
    val count: Int,
    /** Only with the subscription. */
    val isClosed: Boolean = false,
) {
    val isReady get() = isOn && lessons.size >= count
}
