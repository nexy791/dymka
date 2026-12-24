package com.ribsky.test.model

import com.ribsky.domain.model.test.BaseTestModel

/** A row with a checkbox. */
data class CheckItem(
    val id: String,
    val title: String,
    val description: String = "",
    val picture: Picture,
    val isChecked: Boolean,
    /** Only with the subscription. */
    val isClosed: Boolean,
) {

    sealed interface Picture {

        /** The icon of the test in its colours. */
        data class Test(val test: BaseTestModel) : Picture

        data class Emoji(val text: String, val background: String) : Picture
    }
}
