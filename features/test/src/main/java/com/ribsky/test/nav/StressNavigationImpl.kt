package com.ribsky.test.nav

import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import com.ribsky.navigation.features.StressNavigation
import com.ribsky.test.ui.stress.StressActivity

class StressNavigationImpl : StressNavigation {

    override fun navigate(navigation: Context, callback: ActivityResultLauncher<Intent>) {
        callback.launch(Intent(navigation, StressActivity::class.java))
    }
}
