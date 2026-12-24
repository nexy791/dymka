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

    @Parcelize
    object Loading : ChatModel() {
        override val id: Int = Random.nextInt()
    }
}
