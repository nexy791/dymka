package com.ribsky.bot.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlin.random.Random

sealed class ChatModel : Parcelable {

    abstract val id: Int

    @Parcelize
    class User(val message: String, override val id: Int = Random.nextInt()) : ChatModel()

    @Parcelize
    class Bot(val message: String, val label: String? = null, override val id: Int = Random.nextInt()) :
        ChatModel()

    /** An offer of the cat, the [questions] are buttons under it. A used question goes away. */
    @Parcelize
    class Offer(
        val message: String,
        val questions: List<Question>,
        override val id: Int = Random.nextInt(),
    ) : ChatModel()

    /**
     * @param label what the user sees
     * @param text what the cat gets
     * @param task the mistake it is about, null when it is about all of them
     */
    @Parcelize
    data class Question(val label: String, val text: String, val task: String? = null) : Parcelable

    @Parcelize
    object Loading : ChatModel() {
        override val id: Int = Random.nextInt()
    }
}
