package com.ribsky.data.service.news

interface NewsService {

    /** Only the phones in the topic get the messages from the Firebase console. */
    fun setInTopic(topic: String, isIn: Boolean)
}
