package com.ribsky.account.nav

import android.os.Bundle
import androidx.navigation.NavController
import com.ribsky.navigation.alias.navId
import com.ribsky.navigation.features.ProfileNavigation

class ProfileNavigationImpl : ProfileNavigation {

    override fun navigate(navigation: NavController, params: ProfileNavigation.Params) {
        navigation.navigate(
            navId.profileDialog,
            Bundle().apply { putInt(ProfileNavigation.KEY_ID, params.id) }
        )
    }
}
