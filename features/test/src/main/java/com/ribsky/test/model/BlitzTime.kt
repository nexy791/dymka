package com.ribsky.test.model

/** The length of a round. */
enum class BlitzTime(val seconds: Int, val title: String, val shortTitle: String) {
    HALF_MINUTE(30, "30 секунд", "30 с"),
    MINUTE(60, "хвилину", "1 хв"),
    THREE_MINUTES(180, "3 хвилини", "3 хв"),
    FIVE_MINUTES(300, "5 хвилин", "5 хв");

    companion object {
        fun of(seconds: Int): BlitzTime = entries.find { it.seconds == seconds } ?: MINUTE
    }
}
