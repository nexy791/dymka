package com.ribsky.navigation.features

import android.content.Context
import com.ribsky.navigation.base.Base
import com.ribsky.navigation.base.NavigationWithParams

interface GameNavigation : NavigationWithParams<Context, GameNavigation.Params> {

    data class Params(
        val testId: String,
    ) : Base.Params

    companion object {
        const val KEY_GAME_TEST_ID: String = "picked_id"
    }
}
