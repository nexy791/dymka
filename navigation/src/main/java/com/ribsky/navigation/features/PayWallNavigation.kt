package com.ribsky.navigation.features

import android.os.Parcelable
import androidx.fragment.app.FragmentManager
import com.ribsky.navigation.base.Base
import com.ribsky.navigation.base.NavigationWithResultAndParams
import kotlinx.parcelize.Parcelize

interface PayWallNavigation : NavigationWithResultAndParams<FragmentManager, PayWallNavigation.Params, PayWallNavigation.Callback> {

    // The date is a text to show, for the welcome discount it is the end in milliseconds
    @Parcelize
    data class Params(val date: String, val isWelcome: Boolean) : Base.Params, Parcelable

    interface Callback {
        fun onDiscount()
        fun onWelcome()
        fun onLater() {}
    }

}