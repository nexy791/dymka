package com.ribsky.account.award

import androidx.annotation.ColorInt
import com.ribsky.domain.model.award.Award
import com.ribsky.domain.model.award.AwardGroup

/**
 * How an award looks on the screen.
 *
 * @param hint what to do for a closed one
 * @param reason what an earned one is given for
 */
enum class AwardLook(val award: Award, val icon: String, val title: String, val hint: String, val reason: String) {
    FIRST_LESSON(Award.FIRST_LESSON, "🐾", "Перший урок", "Пройди свій перший урок", "За перший пройдений урок"),
    LESSONS_10(Award.LESSONS_10, "📖", "10 уроків", "Пройди 10 уроків", "За 10 пройдених уроків"),
    LESSONS_25(Award.LESSONS_25, "🎓", "25 уроків", "Пройди 25 уроків", "За 25 пройдених уроків"),
    LESSONS_50(Award.LESSONS_50, "🚀", "50 уроків", "Пройди 50 уроків", "За 50 пройдених уроків"),
    LESSONS_100(Award.LESSONS_100, "🏛️", "100 уроків", "Пройди 100 уроків", "За 100 пройдених уроків"),
    STREAK_3(Award.STREAK_3, "🌱", "3 дні поспіль", "Займайся 3 дні поспіль", "За 3 дні занять без перерви"),
    STREAK_7(Award.STREAK_7, "🔥", "7 днів поспіль", "Займайся 7 днів поспіль", "За цілий тиждень занять без перерви"),
    STREAK_14(Award.STREAK_14, "💪", "14 днів поспіль", "Займайся 14 днів поспіль", "За два тижні занять без перерви"),
    STREAK_30(Award.STREAK_30, "🏆", "30 днів поспіль", "Займайся 30 днів поспіль", "За цілий місяць занять без перерви"),
    STREAK_100(Award.STREAK_100, "👑", "100 днів поспіль", "Займайся 100 днів поспіль", "За 100 днів занять без перерви"),
    STREAK_365(Award.STREAK_365, "🌍", "Рік поспіль", "Займайся 365 днів поспіль", "За цілий рік занять без перерви"),
    THREE_STARS(
        Award.THREE_STARS, "⭐", "Перші 3 зірки",
        "Пройди будь-який урок без жодної помилки", "За урок без жодної помилки"
    ),
    STARS_100(Award.STARS_100, "🌟", "100 зірок", "Збери 100 зірок в уроках", "За 100 зірок в уроках"),
    TOPIC_DONE(Award.TOPIC_DONE, "📚", "Ціла тема", "Пройди всі уроки однієї теми", "За всі пройдені уроки однієї теми"),
    TOPIC_STARS(
        Award.TOPIC_STARS, "💎", "Тема без помилок",
        "Збери всі зірки в одній темі", "За всі зірки в одній темі"
    ),
    ANSWERS_100(
        Award.ANSWERS_100, "💯", "100 відповідей",
        "Дай 100 правильних відповідей у тестах", "За 100 правильних відповідей у тестах"
    ),
    ANSWERS_500(
        Award.ANSWERS_500, "🎯", "500 відповідей",
        "Дай 500 правильних відповідей у тестах", "За 500 правильних відповідей у тестах"
    ),
    ANSWERS_1000(
        Award.ANSWERS_1000, "🧠", "1000 відповідей",
        "Дай 1000 правильних відповідей у тестах", "За 1000 правильних відповідей у тестах"
    ),
    ANSWERS_5000(
        Award.ANSWERS_5000, "🦉", "5000 відповідей",
        "Дай 5000 правильних відповідей у тестах", "За 5000 правильних відповідей у тестах"
    ),
    BLITZ_10(
        Award.BLITZ_10, "⚡", "Бліц: 10+",
        "Дай 10 правильних відповідей за один бліц", "За 10 правильних відповідей в одному бліці"
    ),
    BLITZ_20(
        Award.BLITZ_20, "🌪️", "Бліц: 20+",
        "Дай 20 правильних відповідей за один бліц", "За 20 правильних відповідей в одному бліці"
    ),
    STRESS_50(Award.STRESS_50, "Á", "50 наголосів", "Вивчи 50 наголосів у тренажері", "За 50 вивчених наголосів"),
    STRESS_100(Award.STRESS_100, "🎤", "100 наголосів", "Вивчи 100 наголосів у тренажері", "За 100 вивчених наголосів"),
    STORIES_5(Award.STORIES_5, "📬", "5 добірок", "Прочитай 5 добірок до кінця", "За 5 прочитаних добірок"),
    STORIES_20(Award.STORIES_20, "🗞️", "20 добірок", "Прочитай 20 добірок до кінця", "За 20 прочитаних добірок");

    companion object {
        fun of(award: Award): AwardLook = entries.first { it.award == award }
    }
}

/** The medals of one group have one color, from [light] to [dark]. */
enum class AwardGroupLook(val group: AwardGroup, val title: String, @ColorInt val light: Int, @ColorInt val dark: Int) {
    LESSONS(AwardGroup.LESSONS, "Уроки", 0xFF9ED6FF.toInt(), 0xFF3E9CEC.toInt()),
    STREAK(AwardGroup.STREAK, "Серія днів", 0xFFFFC09A.toInt(), 0xFFFF6E40.toInt()),
    STARS(AwardGroup.STARS, "Зірки й теми", 0xFFFFE59A.toInt(), 0xFFF2AC2A.toInt()),
    TESTS(AwardGroup.TESTS, "Тести", 0xFFD6C5FF.toInt(), 0xFF8D67EA.toInt()),
    GAMES(AwardGroup.GAMES, "Бліц і наголоси", 0xFFB0EBC2.toInt(), 0xFF3FB56C.toInt()),
    STORIES(AwardGroup.STORIES, "Добірки", 0xFFFFC4DC.toInt(), 0xFFEC689E.toInt());

    companion object {
        fun of(group: AwardGroup): AwardGroupLook = entries.first { it.group == group }
    }
}
