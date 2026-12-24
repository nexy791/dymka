package com.ribsky.lessons.nav

import android.os.Bundle
import androidx.navigation.NavController
import androidx.navigation.fragment.FragmentNavigatorExtras
import androidx.navigation.navOptions
import com.ribsky.navigation.alias.navId
import com.ribsky.navigation.features.LessonsNavigation

class LessonsNavigationImpl : LessonsNavigation {
    override fun navigate(navigation: NavController, params: LessonsNavigation.Params) {
        navigation.navigate(
            navId.lessonsFragment,
            Bundle().apply {
                putString(LessonsNavigation.KEY_ID, params.paragraphId)
                putString(LessonsNavigation.KEY_LESSON_ID, params.lessonId)
            },
            // The next lesson can be in another topic: going back leads to the feed, not to the old topic
            navOptions { popUpTo(navId.lessonsFragment) { inclusive = true } },
            params.card?.let { FragmentNavigatorExtras(it to LessonsNavigation.TRANSITION_NAME) }
        )
    }
}
