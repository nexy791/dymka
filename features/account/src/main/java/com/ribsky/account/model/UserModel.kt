package com.ribsky.account.model

import com.ribsky.domain.model.award.AwardModel

data class UserModel(
    val name: String,
    val email: String,
    val image: String,
    val isPrem: Boolean,
    val streak: StreakModel,
    val lessons: LessonModel,
    val books: Int,
    val stars: StarsModel,
    val bio: List<String>,
    /** Null when the version of the user does not send it yet. */
    val blitzRecord: Int?,
    val stress: StressModel?,
    /** Empty when another user has none, or their version does not send them yet. */
    val awards: List<AwardModel>,
) {

    data class StreakModel(val day: Int, val isStreak: Boolean)
    data class LessonModel(val count: Int, val lessons: Int)
    data class StarsModel(val count: Int, val stars: Int)
    /** @param words zero while the list of the words is not loaded */
    data class StressModel(val count: Int, val words: Int)

}
