package com.ribsky.test.nav

import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import com.ribsky.navigation.features.BlitzNavigation
import com.ribsky.test.ui.blitz.BlitzActivity

class BlitzNavigationImpl : BlitzNavigation {

    override fun navigate(navigation: Context, callback: ActivityResultLauncher<Intent>) {
        callback.launch(Intent(navigation, BlitzActivity::class.java))
    }
}
