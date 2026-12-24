package com.ribsky.data.service.news

import com.google.firebase.messaging.FirebaseMessaging

class NewsServiceImpl(
    private val messaging: FirebaseMessaging,
) : NewsService {

    // Firebase remembers both requests and repeats them until there is a connection
    override fun setInTopic(topic: String, isIn: Boolean) {
        if (isIn) messaging.subscribeToTopic(topic) else messaging.unsubscribeFromTopic(topic)
    }
}
