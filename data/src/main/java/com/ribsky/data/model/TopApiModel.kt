package com.ribsky.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
@Entity
data class TopApiModel(
    var name: String = "",
    var image: String = "",
    var score: Int = 0,
    var streak: Int = 0,
    var lessonsCount: Int = 0,
    var hasPrem: Boolean = false,
    @PrimaryKey(autoGenerate = true) var id: Int = 0,
    var type: Type? = null,

    var bioLevel: Int = -1,
    var bioGoal: Int = -1,

    var starsCount: Int = 0,
    var uid: String = "",

    var blitzRecord: Int = 0,
    var stressCount: Int = 0,
    var awards: List<String> = emptyList(),
) {
    enum class Type {
        TEST, LESSON, STREAK, PREMIUM, STAR, BLITZ,
        NEAR_STARS, NEAR_TEST
    }

    /** The row of the user in one ranking. Its id stays the same after every load, so an open list still finds it. */
    fun toRow(type: Type): TopApiModel = copy(type = type, id = (type.name + uid).hashCode())

    companion object {

        fun fromUserApi(
            userApiModel: UserApiModel,
            type: Type,
            uid: String,
        ) = TopApiModel(
            uid = uid,
            name = userApiModel.name,
            image = userApiModel.image,
            score = userApiModel.score,
            streak = userApiModel.streak,
            lessonsCount = userApiModel.lessonsCount,
            hasPrem = userApiModel.hasPrem,
            bioLevel = userApiModel.bioLevel,
            bioGoal = userApiModel.bioGoal,
            starsCount = userApiModel.starsCount,
            blitzRecord = userApiModel.blitzRecord,
            stressCount = userApiModel.stressCount,
            awards = userApiModel.awards,
        ).toRow(type)

    }
}
