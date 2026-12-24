package com.ribsky.domain.model.top

import com.ribsky.domain.model.award.Award

interface BaseTopModel {
    val name: String
    val image: String
    val score: Int
    val streak: Int
    val lessonsCount: Int
    var hasPrem: Boolean
    var id: Int
    var bioLevel: Int
    var bioGoal: Int

    var starsCount: Int
    val uid: String

    val blitzRecord: Int
    val stressCount: Int

    /** Empty when the version of the user does not send them yet. */
    val awards: List<Award>
}
