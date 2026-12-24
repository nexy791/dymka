package com.ribsky.lessons.model

import com.ribsky.domain.model.lesson.NextLesson
import com.ribsky.domain.model.paragraph.BaseParagraphModel
import com.ribsky.domain.model.top.BaseTopModel
import com.ribsky.domain.model.top.TopPlace

/**
 * What a finished lesson has changed.
 *
 * @param stars for this try
 * @param bestStars for the best try, this one counts too
 * @param newStars how many of them are more than before
 * @param nextTopic null when the stars open nothing
 * @param place null when it is too low to be known
 * @param overtaken the user and those whom they have overtaken, empty when there are none
 * @param ahead the user and those who are next in the ranking, empty when there are none
 */
data class LessonResult(
    val stars: Int,
    val bestStars: Int,
    val newStars: Int,
    val topicStars: StarModel,
    val nextTopic: NextTopic?,
    val place: TopPlace?,
    val overtaken: List<BaseTopModel>,
    val ahead: List<BaseTopModel>,
    val nextLesson: NextLesson?,
) {

    /** @param starsLeft 0 when this lesson has opened it */
    data class NextTopic(val name: String, val starsLeft: Int) {

        companion object {

            /** The topic after [paragraphId] when it is closed or has been opened by the last [newStars]. */
            fun create(paragraphs: List<BaseParagraphModel>, paragraphId: String, newStars: Int): NextTopic? {
                val index = paragraphs.indexOfFirst { it.id == paragraphId }
                val topic = paragraphs.getOrNull(index + 1).takeIf { index != -1 } ?: return null
                val starsLeft = (topic.stars - topic.starsHave).coerceAtLeast(0)
                val wasOpen = topic.starsHave - newStars >= topic.stars
                // An earlier topic may keep this one closed
                val isStillClosed = starsLeft == 0 && !topic.isEnoughStars
                // A topic without lessons is in development
                if (topic.isEmpty || wasOpen || isStillClosed) return null
                return NextTopic(topic.name, starsLeft)
            }
        }
    }
}
