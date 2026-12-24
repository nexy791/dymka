package com.ribsky.tests.model

/** A row of the list with the tests. */
sealed interface TestsItem {

    data class Shelf(
        val shelf: TestShelf,
        val count: Int,
    ) : TestsItem

    data class Test(
        val test: TestModel,
        /** Per cent of the right answers, null while the user has not been there. */
        val share: Int?,
    ) : TestsItem
}
