package com.ribsky.lessons.ui

import com.ribsky.common.alias.commonColor
import com.ribsky.common.utils.ext.ViewExt.Companion.formatDays
import com.ribsky.common.utils.ext.ViewExt.Companion.formatPlace
import com.ribsky.common.utils.ext.ViewExt.Companion.formatStarsV3
import com.ribsky.dialogs.factory.success.LessonSummarySheet
import com.ribsky.lessons.model.LessonResult

/** The texts of the summary after a lesson. */
class LessonSummaryRows(private val result: LessonResult) {

    fun createStars(onDetails: () -> Unit) = LessonSummarySheet.Row(
        emoji = "⭐",
        color = commonColor.stars_background,
        title = when {
            result.newStars > 0 -> "+${result.newStars.formatStarsV3()}"
            result.stars > 0 -> "${result.stars} з 3 зірочок"
            result.bestStars > 0 -> "Цього разу без зірочок"
            else -> "Поки без зірочок"
        },
        description = getStarsDescription(),
        onDetails = onDetails
    )

    private fun getStarsDescription(): String {
        val nextTopic = result.nextTopic
        return when {
            nextTopic != null && nextTopic.starsLeft == 0 -> "Відкрито нову тему «${nextTopic.name}»!"
            result.bestStars > result.stars -> "Найкращий результат: ${result.bestStars.formatStarsV3()}"
            result.stars == 0 -> "Пройди цей урок без помилок і отримай зірки"
            nextTopic != null -> "До теми «${nextTopic.name}» ще ${nextTopic.starsLeft}"
            else -> "У цій темі вже ${result.topicStars.stars} з ${result.topicStars.allStars}"
        }
    }

    fun createStreak(days: Int, onDetails: () -> Unit) = LessonSummarySheet.Row(
        emoji = "\uD83D\uDD25",
        color = commonColor.streak_background,
        title = if (days > 1) "${days.formatDays()} поспіль" else "Серію розпочато",
        description = if (days > 1) "Сьогодні вже зараховано" else "Повертайся завтра, щоб її продовжити",
        onDetails = onDetails
    )

    /** Null when nothing is known about the ranking, for example without internet on the first day. */
    fun createTop(onDetails: () -> Unit): LessonSummarySheet.Row? {
        val place = result.place
        val isKnown = result.overtaken.isNotEmpty() || result.ahead.isNotEmpty()
        // The same number of stars is not enough
        val starsToNext = result.ahead.takeIf { it.size > 1 }?.let { (user, next) -> next.starsCount - user.starsCount + 1 }
        val goal = starsToNext?.let { "До наступного місця ще ${it.formatStarsV3()}" }
        val (title, description) = when {
            place != null -> "${place.place.formatPlace()} місце у рейтингу" to when {
                place.oldPlace != null && place.oldPlace!! > place.place -> "Було ${place.oldPlace!!.formatPlace()}"
                place.place == 1 -> "Вище вже нікого"
                else -> goal ?: "Рейтинг за зірочками"
            }

            result.overtaken.isNotEmpty() -> "Вище у рейтингу" to "Подивись, хто тепер позаду"
            goal != null -> "Рейтинг за зірочками" to goal
            else -> return null
        }
        return LessonSummarySheet.Row(
            emoji = "\uD83C\uDFC6",
            color = commonColor.track,
            title = title,
            description = description,
            onDetails = onDetails.takeIf { isKnown }
        )
    }
}
