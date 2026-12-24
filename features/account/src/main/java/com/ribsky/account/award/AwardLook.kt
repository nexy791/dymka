package com.ribsky.account.award

import com.ribsky.domain.model.award.Award

/**
 * How an award looks on the screen.
 *
 * @param hint what to do for a closed one
 * @param reason what an earned one is given for
 */
enum class AwardLook(val award: Award, val icon: String, val title: String, val hint: String, val reason: String) {
    FIRST_LESSON(
        Award.FIRST_LESSON, "\uD83D\uDC3E", "Перший урок",
        "Пройди свій перший урок", "За перший пройдений урок"
    ),
    THREE_STARS(
        Award.THREE_STARS, "⭐", "Перші 3 зірки",
        "Пройди будь-який урок без жодної помилки", "За урок без жодної помилки"
    ),
    STREAK_7(
        Award.STREAK_7, "\uD83D\uDD25", "7 днів поспіль",
        "Займайся 7 днів поспіль", "За цілий тиждень занять без перерви"
    ),
    BLITZ_10(
        Award.BLITZ_10, "⚡", "Бліц: 10+",
        "Дай 10 правильних відповідей за один бліц", "За 10 правильних відповідей в одному бліці"
    ),
    ANSWERS_100(
        Award.ANSWERS_100, "\uD83D\uDCAF", "100 відповідей",
        "Дай 100 правильних відповідей у тестах", "За 100 правильних відповідей у тестах"
    ),
    STRESS_50(
        Award.STRESS_50, "Á", "50 наголосів",
        "Вивчи 50 наголосів у тренажері", "За 50 вивчених наголосів"
    ),
    TOPIC_DONE(
        Award.TOPIC_DONE, "\uD83D\uDCDA", "Ціла тема",
        "Пройди всі уроки однієї теми", "За всі пройдені уроки однієї теми"
    ),
    LESSONS_25(
        Award.LESSONS_25, "\uD83C\uDF93", "25 уроків",
        "Пройди 25 уроків", "За 25 пройдених уроків"
    ),
    STREAK_30(
        Award.STREAK_30, "\uD83C\uDFC6", "30 днів поспіль",
        "Займайся 30 днів поспіль", "За цілий місяць занять без перерви"
    ),
    TOPIC_STARS(
        Award.TOPIC_STARS, "\uD83D\uDC8E", "Тема без помилок",
        "Збери всі зірки в одній темі", "За всі зірки в одній темі"
    ),
    ANSWERS_1000(
        Award.ANSWERS_1000, "\uD83E\uDDE0", "1000 відповідей",
        "Дай 1000 правильних відповідей у тестах", "За 1000 правильних відповідей у тестах"
    ),
    STREAK_100(
        Award.STREAK_100, "\uD83D\uDC51", "100 днів поспіль",
        "Займайся 100 днів поспіль", "За 100 днів занять без перерви"
    );

    companion object {
        fun of(award: Award): AwardLook = entries.first { it.award == award }
    }
}
