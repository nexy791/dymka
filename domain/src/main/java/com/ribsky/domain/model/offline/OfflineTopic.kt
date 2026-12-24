package com.ribsky.domain.model.offline

data class OfflineTopic(
    /** The user wants to have the topic without the internet. */
    val isOn: Boolean,
    val isLoading: Boolean,
    /** The ids of the lessons or tests that are already on the phone. */
    val lessons: Set<String>,
    /** All the files of the topic. */
    val count: Int,
    /** Only with the subscription. */
    val isClosed: Boolean = false,
) {
    val isReady get() = isOn && lessons.size >= count

    companion object {
        /** Instead of a topic: all the tests with the stress words. */
        const val TESTS_ID = "tests"
    }
}
