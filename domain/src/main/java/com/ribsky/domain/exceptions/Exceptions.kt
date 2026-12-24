package com.ribsky.domain.exceptions

object Exceptions {

    class AuthException : Exception()

    // The Google account already has its own progress
    class AccountExistsException : Exception()

    class UnknownException : Exception()

    class NoInternetException : Exception()
}
