package com.ribsky.top.model

import com.ribsky.common.utils.ext.ViewExt.Companion.formatAnswers
import com.ribsky.common.utils.ext.ViewExt.Companion.formatDays
import com.ribsky.common.utils.ext.ViewExt.Companion.formatPoints
import com.ribsky.common.utils.ext.ViewExt.Companion.formatStarsCount

/** What the user has to do to overtake the next one: get [missing] more and take [place]. */
data class TopGoal(val missing: Int, val place: Int) {

    fun getText(type: TopModel.ViewType): String {
        val count = when (type) {
            TopModel.ViewType.TEST -> missing.formatPoints()
            TopModel.ViewType.STREAK -> missing.formatDays()
            TopModel.ViewType.STARS -> missing.formatStarsCount()
            TopModel.ViewType.BLITZ -> missing.formatAnswers()
        }
        return "Ще $count — і ти на $place-му місці\u00A0😻"
    }

    companion object {

        /**
         * @param users the visible users from the first to the last
         * @param user the user of the app with their place, -1 when they are not in the list
         */
        fun find(users: List<TopModel>, user: TopModel): TopGoal? {
            val next = (if (user.position == -1) users.lastOrNull() else users.getOrNull(user.position - 2)) ?: return null
            val value = next.value + 1
            // The list is loaded once in a few hours, the user may have overtaken them already
            val missing = (value - user.value).takeIf { it > 0 } ?: return null
            // Several users may have the same value, they are overtaken together
            val above = users.count { it.position != user.position && it.value >= value }
            return TopGoal(missing, above + 1)
        }
    }
}
