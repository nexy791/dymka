package com.ribsky.data.service.news

import com.google.firebase.messaging.FirebaseMessaging

class NewsServiceImpl(
    private val messaging: FirebaseMessaging,
) : NewsService {

    // Firebase remembers both requests and repeats them until there is a connection
    override fun setInTopic(isIn: Boolean) {
        if (isIn) messaging.subscribeToTopic(TOPIC) else messaging.unsubscribeFromTopic(TOPIC)
    }

    private companion object {
        // The same name is typed in the console
        const val TOPIC = "news"
    }
}
