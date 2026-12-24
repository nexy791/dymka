package com.ribsky.navigation.features

import android.content.Context
import android.content.Intent
import android.os.Parcelable
import androidx.activity.result.ActivityResultLauncher
import com.ribsky.navigation.base.Base
import com.ribsky.navigation.base.NavigationWithResultAndParams
import kotlinx.parcelize.Parcelize

interface TestNavigation : NavigationWithResultAndParams<Context, TestNavigation.Params, ActivityResultLauncher<Intent>> {

    @Parcelize
    data class Params(
        val testId: String,
    ) : Base.Params, Parcelable

    /** The screens with questions give it back. */
    @Parcelize
    data class Result(
        val score: Int,
        /** Null when all the answers were right. */
        val review: BotNavigation.Review? = null,
        /** The answers have completed the day of the streak. */
        val isStreakPassed: Boolean = false,
    ) : Parcelable

    companion object {
        const val KEY_TEST_ID = "testId"
        const val KEY_TEST_RESULT = "testResult"

        /** Instead of a test: the words that the user has saved. */
        const val FAVORITES_ID = "fav"
    }
}
