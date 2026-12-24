package com.ribsky.feed.model

import com.ribsky.domain.model.lesson.BaseLessonModel
import com.ribsky.domain.model.paragraph.BaseParagraphModel

/** What a closed topic needs. The topics open one after another, so it is always about the nearest closed one. */
data class TopicLimitModel(
    /** The topic that gives the stars. */
    val topicId: String,
    val topicName: String,
    val nextTopicName: String,
    /** The user has tapped on a topic that is further than the nearest closed one. */
    val isFurther: Boolean,
    val stars: Int,
    val needStars: Int,
    /** The lessons that can still give stars, those that give more come first. */
    val lessons: List<BaseLessonModel>,
) {

    companion object {

        private const val STARS_PER_LESSON = 3

        /** Null when the topic is open. */
        fun create(
            topicId: String,
            topics: List<BaseParagraphModel>,
            lessons: List<BaseLessonModel>,
        ): TopicLimitModel? {
            val index = topics.indexOfFirst { !it.isEnoughStars }
            if (index < 1 || topics.indexOfFirst { it.id == topicId } < index) return null
            val topic = topics[index - 1]
            val nextTopic = topics[index]
            return TopicLimitModel(
                topicId = topic.id,
                topicName = topic.name,
                nextTopicName = nextTopic.name,
                isFurther = nextTopic.id != topicId,
                stars = nextTopic.starsHave,
                needStars = nextTopic.stars,
                lessons = lessons
                    .filter { it.paragraphId == topic.id && !it.isInProgress() && it.isOpenFor(isSub = false) }
                    .filter { it.stars < STARS_PER_LESSON }
                    .sortedWith(compareBy({ it.stars }, { it.sort }))
            )
        }
    }
}
