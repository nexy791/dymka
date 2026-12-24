package com.ribsky.common.utils.news

/** The messages about new stories, lessons and tests that are sent from the Firebase console. */
interface NewsManager {

    /** Decides again if this phone gets the next message. */
    fun update()
}
