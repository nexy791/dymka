package com.ribsky.domain.model.blitz

/** What a round of the blitz is made of. */
data class BlitzSettings(
    /** In seconds. */
    val time: Int = RECORD_TIME,
    /** The round is over after so many right answers. Null when only the time ends it. */
    val goal: Int? = null,
    /** The ids of the chosen tests. Null for all the tests that are open. */
    val tests: Set<String>? = null,
) {

    /** The ranking compares the answers of one minute, so a longer round gives no record. */
    val isRecordCounted: Boolean get() = time <= RECORD_TIME

    companion object {
        const val RECORD_TIME = 60
    }
}
