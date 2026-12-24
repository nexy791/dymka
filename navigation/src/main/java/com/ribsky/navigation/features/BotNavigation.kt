package com.ribsky.navigation.features

import android.content.Context
import android.os.Parcelable
import com.ribsky.navigation.base.Base
import com.ribsky.navigation.base.NavigationWithParams
import kotlinx.parcelize.Parcelize

interface BotNavigation : NavigationWithParams<Context, BotNavigation.Params> {

    @Parcelize
    data class Params(
        val text: String? = null,
        /** The text is a task from a lesson: it may be longer than a question typed by the user. */
        val isLesson: Boolean = false,
        /** The task of the lesson. The user sees only it, the [text] is written for the model. */
        val task: String? = null,
        val review: Review? = null,
        val talk: Talk? = null,
    ) : Base.Params, Parcelable

    /** The wrong answers of a finished test or lesson, the cat explains each of them. */
    @Parcelize
    data class Review(
        val mistakes: List<Mistake>,
        /** All the wrong answers, after a long test only the last of them are in [mistakes]. */
        val count: Int = mistakes.size,
        /** The text of the lesson, so the cat explains the same rules. */
        val lesson: String? = null,
    ) : Parcelable

    /** The cat has already explained the [mistake] under the test, the chat goes on from its [answer]. */
    @Parcelize
    data class Talk(val mistake: Mistake, val answer: String) : Parcelable

    @Parcelize
    data class Mistake(
        val task: String,
        val options: List<String> = emptyList(),
        val picked: String,
        val correct: String,
        /** Only a word of a test has it, so the word can be saved. */
        val wordId: String? = null,
    ) : Parcelable {

        /** The most usual task says nothing in a list. */
        val question: String get() = task.substringAfter("правильний варіант — ")
    }

    companion object {
        const val PARAM = "param"
    }

}
