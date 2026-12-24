package com.ribsky.domain.usecase.award

import com.ribsky.domain.model.award.Award
import com.ribsky.domain.model.award.AwardGroup
import com.ribsky.domain.model.award.AwardModel
import com.ribsky.domain.model.lesson.BaseLessonModel
import com.ribsky.domain.model.streak.StreakHistory
import com.ribsky.domain.repository.ActiveRepository
import com.ribsky.domain.repository.ArticleMarksRepository
import com.ribsky.domain.repository.AwardRepository
import com.ribsky.domain.repository.BlitzRepository
import com.ribsky.domain.repository.StreakRepository
import com.ribsky.domain.usecase.lesson.LessonInteractor
import com.ribsky.domain.usecase.stress.StressInteractor

interface AwardInteractor {

    /** Everything comes from the saved progress, so what was reached before the awards counts too. */
    suspend fun getAwards(): List<AwardModel>
}

class AwardInteractorImpl(
    private val awardRepository: AwardRepository,
    private val activeRepository: ActiveRepository,
    private val streakRepository: StreakRepository,
    private val blitzRepository: BlitzRepository,
    private val stressInteractor: StressInteractor,
    private val lessonInteractor: LessonInteractor,
    private val articleMarksRepository: ArticleMarksRepository,
) : AwardInteractor {

    override suspend fun getAwards(): List<AwardModel> {
        val counts = getCounts()
        // The progress can go down: a lost streak, a forgotten stress, new lessons in a topic. The award stays
        val saved = awardRepository.getEarned()
        val earned = saved + Award.entries.filter { counts.getValue(it) >= it.goal }
        if (earned != saved) awardRepository.setEarned(earned)
        return Award.entries.map {
            AwardModel(it, isEarned = it in earned, count = counts.getValue(it).coerceIn(0, it.goal))
        }
    }

    private suspend fun getCounts(): Map<Award, Int> {
        val streak = maxOf(streakRepository.getCurrentStreak(), getLongestStreak(streakRepository.getHistory()))
        val answers = activeRepository.getTestScore()
        val lessons = activeRepository.getActiveLessons().distinct().size
        val stars = activeRepository.getStars().values
        // The lessons that are not written yet do not count
        val topics = lessonInteractor.getLessons().filterNot { it.isInProgress() }.groupBy { it.paragraphId }.values
        return Award.entries.associateWith {
            when (it) {
                Award.THREE_STARS -> stars.count { count -> count >= STARS_PER_LESSON }
                Award.STARS_100 -> stars.sum()
                Award.TOPIC_DONE -> topics.count { topic -> topic.all(BaseLessonModel::isDone) }
                Award.TOPIC_STARS -> topics.count { topic -> topic.all { lesson -> lesson.stars >= STARS_PER_LESSON } }
                Award.BLITZ_10, Award.BLITZ_20 -> blitzRepository.getRecord()
                Award.STRESS_50, Award.STRESS_100 -> stressInteractor.getLearnedCount()
                else -> when (it.group) {
                    AwardGroup.STREAK -> streak
                    AwardGroup.TESTS -> answers
                    AwardGroup.STORIES -> articleMarksRepository.getRead().size
                    else -> lessons
                }
            }
        }
    }

    /** The most days in a row, a frozen day does not break the row and does not count. */
    private fun getLongestStreak(history: StreakHistory): Int {
        var longest = 0
        var current = 0
        val lastDay = (history.done + history.frozen).maxOrNull() ?: return 0
        for (day in 0..lastDay) {
            when (day) {
                in history.done -> current++
                in history.frozen -> Unit
                else -> current = 0
            }
            longest = maxOf(longest, current)
        }
        return longest
    }

    private companion object {
        const val STARS_PER_LESSON = 3
    }
}
