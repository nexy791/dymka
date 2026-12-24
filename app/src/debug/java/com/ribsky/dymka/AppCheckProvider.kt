package com.ribsky.dymka

import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

/**
 * A build from Android Studio is not from Google Play. It writes a debug token to the log,
 * the functions answer after the token is added in Firebase: App Check, Apps, Manage debug tokens.
 */
val appCheckProvider: AppCheckProviderFactory get() = DebugAppCheckProviderFactory.getInstance()
