package com.ribsky.tests.model

import com.ribsky.domain.model.test.BaseTestModel

/** The parts of the list with the tests, in the order of the screen. */
enum class TestShelf(
    /** The value of the field on the server. */
    private val id: String,
    val title: String,
    /** The files with the questions of the tests that stand here when their card does not name the shelf. */
    private vararg val files: String,
) {
    FREE("free", "Для початку"),
    EXAM("exam", "До іспиту", "zno", "nmt"),
    PARTS("parts", "Частини мови", "noun", "adjective", "verb", "time", "names", "parts", "prepositions"),
    SPELLING("spelling", "Правопис і звуки", "spelling", "hyphen", "sounds", "voicing"),
    PUNCTUATION("punctuation", "Розділові знаки", "punctuation", "signs"),
    SENTENCE("sentence", "Речення", "complex", "complicated", "members", "meaning", "endings", "clauses"),
    WORDS("words", "Слова", "foreign", "paronyms", "extra", "feminitives", "proverbs"),
    OTHER("other", "Різне");

    companion object {

        fun of(test: BaseTestModel): TestShelf {
            val file = test.content.substringAfterLast('/').substringBefore('.')
            return entries.find { it.id == test.shelf }
                ?: FREE.takeIf { !test.hasPrem }
                ?: entries.find { file in it.files }
                ?: OTHER
        }
    }
}
