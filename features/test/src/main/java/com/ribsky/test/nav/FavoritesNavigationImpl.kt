package com.ribsky.test.nav

import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import com.ribsky.navigation.features.FavoritesNavigation
import com.ribsky.test.ui.favorites.FavoritesActivity

class FavoritesNavigationImpl : FavoritesNavigation {

    override fun navigate(navigation: Context, callback: ActivityResultLauncher<Intent>) {
        callback.launch(Intent(navigation, FavoritesActivity::class.java))
    }

    override fun openList(context: Context) =
        context.startActivity(FavoritesActivity.createListIntent(context))
}
