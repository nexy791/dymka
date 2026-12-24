package com.ribsky.domain.model.test

interface BaseTestModel {

    val id: String
    val sort: Int
    val title: String
    val description: String
    val image: String
    val content: String
    val hasPrem: Boolean
    val colors: Map<String, String>

    /** The part of the list where the test stands. Null when the card on the server does not name it. */
    val shelf: String? get() = null

    fun getPrimaryColor(): String = colors.getOrElse("primary") { "#000000" }
    fun getBackgroundColor(): String = colors.getOrElse("background") { "#000000" }

    fun isInProgress(): Boolean = content.isEmpty()

    /** The questions of other tests, without a file of its own. */
    val isCollection: Boolean get() = content == COLLECTION

    companion object {
        const val COLLECTION = "."
    }
}
