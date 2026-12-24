package com.ribsky.settings.nav

import android.content.Context
import android.content.Intent
import com.ribsky.navigation.features.CollaborationNavigation
import com.ribsky.settings.ui.collaboration.CollaborationActivity

class CollaborationNavigationImpl : CollaborationNavigation {

    override fun navigate(navigation: Context) {
        navigation.startActivity(Intent(navigation, CollaborationActivity::class.java))
    }
}
