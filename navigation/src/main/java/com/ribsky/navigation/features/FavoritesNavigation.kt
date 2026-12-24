package com.ribsky.navigation.features

import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import com.ribsky.navigation.base.NavigationWithResult

/** The saved words. Gives back [TestNavigation.Result] when the user has repeated them. */
interface FavoritesNavigation : NavigationWithResult<Context, ActivityResultLauncher<Intent>> {

    /** Only to remove a word: there is nothing to repeat and nothing to give back. */
    fun openList(context: Context)
}

