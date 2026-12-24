package com.ribsky.dymka

import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory

/** The functions answer only to an app installed from Google Play. */
val appCheckProvider: AppCheckProviderFactory get() = PlayIntegrityAppCheckProviderFactory.getInstance()
