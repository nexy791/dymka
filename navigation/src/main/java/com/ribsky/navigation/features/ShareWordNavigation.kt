package com.ribsky.navigation.features

import android.content.Context
import android.os.Parcelable
import com.ribsky.navigation.base.Base
import com.ribsky.navigation.base.NavigationWithParams
import kotlinx.parcelize.Parcelize

interface ShareWordNavigation : NavigationWithParams<Context, ShareWordNavigation.Params> {

    @Parcelize
    data class Params(
        val id: Int,
    ) : Base.Params, Parcelable

    companion object {
        const val KEY_SHARE_WORD = "share_key"

        /** The word is the one of the day and not a random one. */
        const val KEY_IS_DAY_WORD = "is_day_word"
    }
}
