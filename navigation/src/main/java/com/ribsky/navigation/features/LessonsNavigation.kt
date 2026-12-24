package com.ribsky.navigation.features

import android.view.View
import androidx.navigation.NavController
import com.ribsky.navigation.base.Base
import com.ribsky.navigation.base.NavigationWithParams

interface LessonsNavigation : NavigationWithParams<NavController, LessonsNavigation.Params> {

    /** The list of lessons grows out of the [card] and folds back into it. */
    data class Params(
        val paragraphId: String,
        val lessonId: String? = null,
        val card: View? = null,
    ) : Base.Params

    companion object {
        const val KEY_ID = "paragraphId"
        const val KEY_LESSON_ID = "lessonId"
        const val TRANSITION_NAME = "lessons"
    }
}
