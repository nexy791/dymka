package com.ribsky.feed.model

import com.ribsky.domain.model.paragraph.BaseParagraphModel

/** The nearest closed topic. It opens for the stars of the topic before it. */
data class StarGoalModel(
    val topicName: String,
    val nextTopicName: String,
    val stars: Int,
    val needStars: Int,
    val nextTopicId: String = "",
) {

    companion object {

        /** Null when there is nothing to open. */
        fun create(paragraphs: List<BaseParagraphModel>): StarGoalModel? {
            val index = paragraphs.indexOfFirst { !it.isEnoughStars }
            // A topic without lessons is still in development
            if (index < 1 || paragraphs[index].isEmpty) return null
            val topic = paragraphs[index - 1]
            val nextTopic = paragraphs[index]
            return StarGoalModel(
                topicName = topic.name,
                nextTopicName = nextTopic.name,
                stars = nextTopic.starsHave,
                needStars = nextTopic.stars,
                nextTopicId = nextTopic.id
            )
        }
    }
}
