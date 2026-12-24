package com.ribsky.domain.model.news

/** What the news are about. The [key] is the name of the topic that is typed in the Firebase console. */
enum class NewsTopic(val key: String) {
    STORIES("stories"),
    LESSONS("lessons"),
    TESTS("tests"),
}
