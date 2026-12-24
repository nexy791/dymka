package com.ribsky.data.model

import com.ribsky.domain.model.user.BaseUserModel
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class UserApiModel(
    override val name: String = "",
    override val email: String = "",
    override val image: String = "",
    override var score: Int = 0,
    override var lessons: Map<String, String> = HashMap(),
    override var lessonsCount: Int = 0,
    override var saved: Map<String, String> = HashMap(),
    override var version: Long = 0,
    override var hasPrem: Boolean = false,
    override var hasDiscount: Boolean = false,

    override var botTotalCount: Long = 0,
    override var streak: Int = 0,
    override var streakLastDay: Long = 0,

    override var bioLevel: Int = -1,
    override var bioGoal: Int = -1,
    override var bioFrom: Int = -1,

    override var starsCount: Int = 0,
    override var stars: Map<String, Int> = HashMap(),

    override var blitzRecord: Int = 0,
    override var stressWords: List<String> = emptyList(),
    override var stressCount: Int = 0,
    override var awards: List<String> = emptyList(),
) : BaseUserModel {

    @JsonClass(generateAdapter = true)
    // Every signed-in user can read "users" for the leaderboard, so the e-mail is not written there.
    // The answers of the cat ("botTotalCount") are counted by the server: functions/index.js
    data class UserApiModelRequest(
        val name: String = "",
        val image: String = "",
        var score: Int = 0,
        var lessons: Map<String, String> = HashMap(),
        var lessonsCount: Int = 0,
        var saved: Map<String, String> = HashMap(),
        var version: Long = 0,
        var hasPrem: Boolean = false,
        var streak: Int = 0,
        var streakLastDay: Long = 0,
        var bioLevel: Int = -1,
        var bioGoal: Int = -1,
        var bioFrom: Int = -1,
        var starsCount: Int = 0,
        var stars: Map<String, Int> = HashMap(),
        var blitzRecord: Int = 0,
        var stressWords: List<String> = emptyList(),
        var stressCount: Int = 0,
        var awards: List<String> = emptyList(),
    ) {
        constructor(user: BaseUserModel) : this(
            name = user.name,
            image = user.image,
            score = user.score,
            lessons = user.lessons,
            lessonsCount = user.lessonsCount,
            saved = user.saved,
            version = user.version,
            hasPrem = user.hasPrem,
            streak = user.streak,
            streakLastDay = user.streakLastDay,
            bioLevel = user.bioLevel,
            bioGoal = user.bioGoal,
            bioFrom = user.bioFrom,
            starsCount = user.starsCount,
            stars = user.stars,
            blitzRecord = user.blitzRecord,
            stressWords = user.stressWords,
            stressCount = user.stressCount,
            awards = user.awards,
        )

        fun toMap(): Map<String, Any?> {
            return mapOf(
                "name" to name,
                // Versions up to 3.0.4 wrote the e-mail here, null removes it
                "email" to null,
                "image" to image,
                "score" to score,
                "lessons" to lessons,
                "lessonsCount" to lessonsCount,
                "saved" to saved,
                "version" to version,
                "hasPrem" to hasPrem,
                "streak" to streak,
                "streakLastDay" to streakLastDay,
                "bioLevel" to bioLevel,
                "bioGoal" to bioGoal,
                "bioFrom" to bioFrom,
                "starsCount" to starsCount,
                "stars" to stars,
                "blitzRecord" to blitzRecord,
                "stressWords" to stressWords,
                "stressCount" to stressCount,
                "awards" to awards,
            )
        }
    }

    constructor(user: BaseUserModel) : this(
        name = user.name,
        email = user.email,
        image = user.image,
        score = user.score,
        lessons = user.lessons,
        lessonsCount = user.lessonsCount,
        saved = user.saved,
        version = user.version,
        hasDiscount = user.hasDiscount,
        hasPrem = user.hasPrem,
        streak = user.streak,
        streakLastDay = user.streakLastDay,
        bioLevel = user.bioLevel,
        bioGoal = user.bioGoal,
        bioFrom = user.bioFrom,
        starsCount = user.starsCount,
        stars = user.stars,
        blitzRecord = user.blitzRecord,
        stressWords = user.stressWords,
        stressCount = user.stressCount,
        awards = user.awards,
    )
}
