package com.ribsky.lesson.model

import com.ribsky.lesson.adapter.chat.factory.type.TypeFactory
import kotlin.random.Random

sealed class ChatModel : BaseItem {

    open val text: String get() = ""

    class Text(
        override val text: String,
        override val id: Int = Random.nextInt(),
    ) : ChatModel() {
        override fun type(typeFactory: TypeFactory): Int = typeFactory.type(this)
    }

    class TextFromUser(
        override val text: String,
        override val id: Int = Random.nextInt(),
    ) : ChatModel() {
        override fun type(typeFactory: TypeFactory): Int = typeFactory.type(this)
    }

    class TranslateText(
        override val text: String,
        override val id: Int = Random.nextInt(),
    ) : ChatModel() {
        override fun type(typeFactory: TypeFactory): Int = typeFactory.type(this)
    }

    class Chips(
        override val text: String,
        val chips: List<String>,
        override var isActive: Boolean = true,
        override val id: Int = Random.nextInt(),
    ) :
        ChatModel(), BaseActiveItem {
        override fun type(typeFactory: TypeFactory): Int = typeFactory.type(this)
    }

    class Test(
        override val text: String,
        val testModel: List<TestModel>,
        override var isActive: Boolean = true,
        override val id: Int = Random.nextInt(),
    ) :
        ChatModel(), BaseActiveItem {
        class TestModel(val text: String, val isTrue: Boolean)

        override fun type(typeFactory: TypeFactory): Int = typeFactory.type(this)
    }

    class Mistake(
        override val text: String,
        override var isActive: Boolean = true,
        override val id: Int = Random.nextInt(),
    ) :
        ChatModel(), BaseActiveItem {
        override fun type(typeFactory: TypeFactory): Int = typeFactory.type(this)
    }

    class Image(val url: String, override val id: Int = Random.nextInt()) : ChatModel() {
        override fun type(typeFactory: TypeFactory): Int = typeFactory.type(this)
    }

    class Answer(
        override val text: String,
        override val id: Int = Random.nextInt(),
        val isCorrect: Boolean,
    ) : ChatModel() {
        override fun type(typeFactory: TypeFactory): Int = typeFactory.type(this)
    }

    /** The cat is writing the next message. */
    object Typing : ChatModel() {
        override val id: Int = Random.nextInt()
        override fun type(typeFactory: TypeFactory): Int = typeFactory.type(this)
    }
}
