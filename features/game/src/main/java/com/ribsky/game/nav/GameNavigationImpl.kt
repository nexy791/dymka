package com.ribsky.game.nav

import android.content.Context
import android.content.Intent
import com.ribsky.game.ui.game.GameActivity
import com.ribsky.navigation.features.GameNavigation

class GameNavigationImpl : GameNavigation {

    override fun navigate(navigation: Context, params: GameNavigation.Params) {
        navigation.startActivity(
            Intent(navigation, GameActivity::class.java).apply {
                putExtra(GameNavigation.KEY_GAME_TEST_ID, params.testId)
            }
        )
    }
}
