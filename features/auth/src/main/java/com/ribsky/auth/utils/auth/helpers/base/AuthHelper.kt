package com.ribsky.auth.utils.auth.helpers.base

interface AuthHelper {

    interface AuthCallback {
        fun onSuccess(idToken: String)
        fun onLoading()
        fun onCancel()
        fun onError(error: Throwable)
    }

    fun auth()
}
