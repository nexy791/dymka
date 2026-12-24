package com.ribsky.domain.model.award

/**
 * The awards of the profile, in every group from the easy ones to the hard ones. The names are stored: do not rename them.
 *
 * @param goal how much is needed, 1 when there is nothing to count
 */
enum class Award(val group: AwardGroup, val goal: Int) {
    FIRST_LESSON(AwardGroup.LESSONS, 1),
    LESSONS_10(AwardGroup.LESSONS, 10),
    LESSONS_25(AwardGroup.LESSONS, 25),
    LESSONS_50(AwardGroup.LESSONS, 50),
    LESSONS_100(AwardGroup.LESSONS, 100),
    STREAK_3(AwardGroup.STREAK, 3),
    STREAK_7(AwardGroup.STREAK, 7),
    STREAK_14(AwardGroup.STREAK, 14),
    STREAK_30(AwardGroup.STREAK, 30),
    STREAK_100(AwardGroup.STREAK, 100),
    STREAK_365(AwardGroup.STREAK, 365),
    THREE_STARS(AwardGroup.STARS, 1),
    STARS_100(AwardGroup.STARS, 100),
    TOPIC_DONE(AwardGroup.STARS, 1),
    TOPIC_STARS(AwardGroup.STARS, 1),
    ANSWERS_100(AwardGroup.TESTS, 100),
    ANSWERS_500(AwardGroup.TESTS, 500),
    ANSWERS_1000(AwardGroup.TESTS, 1000),
    ANSWERS_5000(AwardGroup.TESTS, 5000),
    BLITZ_10(AwardGroup.GAMES, 10),
    BLITZ_20(AwardGroup.GAMES, 20),
    STRESS_50(AwardGroup.GAMES, 50),
    STRESS_100(AwardGroup.GAMES, 100),
    STORIES_5(AwardGroup.STORIES, 5),
    STORIES_20(AwardGroup.STORIES, 20),
}

enum class AwardGroup {
    LESSONS,
    STREAK,
    STARS,
    TESTS,
    GAMES,
    STORIES,
}
