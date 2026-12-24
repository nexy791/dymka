package com.ribsky.domain.usecase.lesson

import com.ribsky.domain.model.lesson.BaseLessonModel
import com.ribsky.domain.model.lesson.NextLesson
import com.ribsky.domain.repository.ActiveRepository
import com.ribsky.domain.repository.LessonProgressRepository
import com.ribsky.domain.usecase.paragraph.ParagraphInteractor

interface NextLessonInteractor {

    /** Only a lesson that can be opened right now, null when there is none. */
    suspend fun getNextLesson(isSub: Boolean): NextLesson?

    suspend fun saveLastLesson(id: String)

    /** All the lessons that can be opened right now, in the order of the course. */
    suspend fun getOpenLessons(isSub: Boolean): List<BaseLessonModel>
}

class NextLessonInteractorImpl(
    private val lessonInteractor: LessonInteractor,
    private val paragraphInteractor: ParagraphInteractor,
    private val activeRepository: ActiveRepository,
    private val lessonProgressRepository: LessonProgressRepository,
) : NextLessonInteractor {

    override suspend fun getNextLesson(isSub: Boolean): NextLesson? {
        val lessons = getOpenLessons(isSub)
        val lastId = activeRepository.getLastLesson()
        val lastIndex = lessons.indexOfFirst { it.id == lastId }
        val last = lessons.getOrNull(lastIndex)
        if (last?.isDone == false) {
            val tasksLeft = lessonProgressRepository.getProgress(last.id)?.tasksLeft
            return NextLesson(last, NextLesson.Reason.STARTED, tasksLeft ?: 0)
        }

        val next = lessons.drop(lastIndex + 1).firstOrNull { !it.isDone }
            ?: lessons.firstOrNull { !it.isDone }
            ?: return null
        val isFirst = last == null && lessons.none { it.isDone }
        return NextLesson(next, if (isFirst) NextLesson.Reason.FIRST else NextLesson.Reason.NEXT)
    }

    override suspend fun saveLastLesson(id: String) = activeRepository.setLastLesson(id)

    override suspend fun getOpenLessons(isSub: Boolean): List<BaseLessonModel> {
        val lessons = lessonInteractor.getLessons().groupBy { it.paragraphId }
        return paragraphInteractor.getParagraphs()
            .filter { isSub || it.isEnoughStars }
            .flatMap { paragraph -> lessons[paragraph.id].orEmpty().sortedBy { it.sort } }
            .filter { !it.isInProgress() && it.isOpenFor(isSub) }
    }
}
