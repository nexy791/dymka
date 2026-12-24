package com.ribsky.top.model

import androidx.annotation.DrawableRes
import com.ribsky.common.alias.commonDrawable
import com.ribsky.domain.model.top.BaseTopModel
import com.ribsky.domain.model.user.BaseUserModel

data class TopModel(
    val topModel: BaseTopModel,
    var position: Int,
    var type: ViewType,
    val goal: TopGoal? = null,
) : BaseTopModel by topModel {

    /** What the ranking counts. */
    enum class ViewType(@DrawableRes val icon: Int) {
        TEST(commonDrawable.ic_outline_collections_bookmark_24),
        STREAK(commonDrawable.ic_round_local_fire_department_24),
        STARS(commonDrawable.ic_round_star_border_24),
        BLITZ(commonDrawable.ic_outline_timer_24)
    }

    val value: Int
        get() = when (type) {
            ViewType.TEST -> score
            ViewType.STREAK -> streak
            ViewType.STARS -> starsCount
            ViewType.BLITZ -> blitzRecord
        }

    constructor(baseUserModel: BaseUserModel, position: Int, type: ViewType) : this(
        com.ribsky.domain.model.top.TopModel(
            name = baseUserModel.name,
            image = baseUserModel.image,
            score = baseUserModel.score,
            lessonsCount = baseUserModel.lessonsCount,
            hasPrem = baseUserModel.hasPrem,
            id = 0,
            streak = baseUserModel.streak,
            bioLevel = baseUserModel.bioLevel,
            bioGoal = baseUserModel.bioGoal,
            starsCount = baseUserModel.starsCount,
            blitzRecord = baseUserModel.blitzRecord,
        ),
        position,
        type
    )
}
