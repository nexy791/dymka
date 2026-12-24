package com.ribsky.data.utils.ext

import com.google.firebase.auth.FirebaseUser

// A guest account linked to Google may keep these fields empty, the data of the provider always has them
val FirebaseUser.accountName: String?
    get() = displayName ?: providerData.firstNotNullOfOrNull { it.displayName }

val FirebaseUser.accountEmail: String?
    get() = email ?: providerData.firstNotNullOfOrNull { it.email }

val FirebaseUser.accountImage: String?
    get() = (photoUrl ?: providerData.firstNotNullOfOrNull { it.photoUrl })?.toString()
