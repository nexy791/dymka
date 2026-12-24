package com.ribsky.domain.model.top

import com.ribsky.domain.model.award.Award

data class TopModel(
    override val name: String,
    override val image: String,
    override val score: Int,
    override val lessonsCount: Int,
    override var hasPrem: Boolean,
    override var id: Int,
    override val streak: Int,
    override var bioLevel: Int,
    override var bioGoal: Int,
    override var starsCount: Int,
    override val uid: String = "",
    override val blitzRecord: Int = 0,
    override val stressCount: Int = 0,
    override val awards: List<Award> = emptyList(),
) : BaseTopModel
