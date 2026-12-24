package com.ribsky.navigation.features

import android.content.Context
import android.os.Bundle
import android.os.Parcelable
import com.ribsky.domain.model.news.NewsTopic
import com.ribsky.navigation.base.Base
import com.ribsky.navigation.base.Navigation
import kotlinx.parcelize.Parcelize

interface MainNavigation : Navigation<Context> {

    /** Opens the main screen and what a notification or another screen asks for. */
    fun navigate(navigation: Context, params: Params?)

    @Parcelize
    data class Params(val type: Type) : Base.Params, Parcelable

    /** @param topic the news of this topic lead there */
    enum class Type(val topic: NewsTopic? = null) {
        STORY(NewsTopic.STORIES),
        LESSON(NewsTopic.LESSONS),
        TEST(NewsTopic.TESTS),
        NEXT_LESSON,
    }

    companion object {
        const val KEY_PARAMS = "mainParams"
        const val KEY_TYPE = "mainType"

        // Firebase puts the name of the topic here by itself
        private const val KEY_FROM = "from"
        private const val TOPIC_PREFIX = "/topics/"

        /** Null when the notification only opens the app. */
        fun getParams(extras: Bundle?): Params? {
            val topic = extras?.getString(KEY_FROM)?.removePrefix(TOPIC_PREFIX)
            val type = extras?.getString(KEY_TYPE)
            return Type.entries.firstOrNull { it.name == type || (topic != null && it.topic?.key == topic) }?.let(::Params)
        }
    }
}
