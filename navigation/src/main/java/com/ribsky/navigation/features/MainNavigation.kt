package com.ribsky.navigation.features

import android.content.Context
import android.os.Bundle
import android.os.Parcelable
import com.ribsky.navigation.base.Base
import com.ribsky.navigation.base.Navigation
import kotlinx.parcelize.Parcelize

interface MainNavigation : Navigation<Context> {

    /** Opens the main screen and what a notification or another screen asks for. */
    fun navigate(navigation: Context, params: Params?)

    @Parcelize
    data class Params(val type: Type, val id: String = "") : Base.Params, Parcelable

    /** The [key] is the name of the field in the data of a message from the Firebase console, its value is the id. */
    enum class Type(val key: String) {
        STORY("story"),
        LESSON("lesson"),
        TEST("test"),
        NEXT_LESSON("next_lesson"),
    }

    companion object {
        const val KEY_PARAMS = "mainParams"

        /** Null when the notification only opens the app. */
        fun getParams(extras: Bundle?): Params? = Type.entries.firstNotNullOfOrNull { type ->
            extras?.getString(type.key)?.trim()?.takeIf { it.isNotEmpty() }?.let { Params(type, it) }
        }
    }
}
