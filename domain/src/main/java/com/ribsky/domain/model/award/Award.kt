package com.ribsky.domain.model.award

/**
 * The awards of the profile, from the easy ones to the hard ones. The names are stored: do not rename them.
 *
 * @param goal how much is needed, 1 when there is nothing to count
 */
enum class Award(val goal: Int) {
    FIRST_LESSON(1),
    THREE_STARS(1),
    STREAK_7(7),
    BLITZ_10(10),
    ANSWERS_100(100),
    STRESS_50(50),
    TOPIC_DONE(1),
    LESSONS_25(25),
    STREAK_30(30),
    TOPIC_STARS(1),
    ANSWERS_1000(1000),
    STREAK_100(100),
}
