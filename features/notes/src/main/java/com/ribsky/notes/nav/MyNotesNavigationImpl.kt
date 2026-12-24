package com.ribsky.notes.nav

import android.content.Context
import android.content.Intent
import com.ribsky.navigation.features.MyNotesNavigation
import com.ribsky.notes.ui.all.MyNotesActivity

class MyNotesNavigationImpl : MyNotesNavigation {

    override fun navigate(navigation: Context) {
        navigation.startActivity(Intent(navigation, MyNotesActivity::class.java))
    }
}
