package com.ribsky.settings.utils

import com.ribsky.settings.model.LibraryModel

/** Everything that goes into the release, with the licenses from the published descriptions of the libraries. */
object Libraries {

    val list = listOf(
        LibraryModel("AndroidX", "Apache License 2.0"),
        LibraryModel("AndroidSVG", "Apache License 2.0"),
        LibraryModel("AvatarView", "Apache License 2.0"),
        LibraryModel("Balloon", "Apache License 2.0"),
        LibraryModel("CircularProgressBar", "Apache License 2.0"),
        LibraryModel("e-Ukraine (шрифт)", "Creative Commons Attribution 4.0. Дмитро Растворцев, Fedoriv"),
        LibraryModel(
            "Firebase Android SDK",
            "Apache License 2.0. Auth та Analytics: Android Software Development Kit License",
        ),
        LibraryModel("FirebaseUI", "Apache License 2.0"),
        LibraryModel("Glide", "BSD, MIT, Apache License 2.0"),
        LibraryModel("glide-svg", "MIT License"),
        LibraryModel("Google Identity, reCAPTCHA", "Android Software Development Kit License"),
        LibraryModel("Google Play Billing", "Android Software Development Kit License"),
        LibraryModel("Google Play Integrity", "Play Integrity API Terms of Service"),
        LibraryModel("Google Play services", "Android Software Development Kit License"),
        LibraryModel("gRPC, PerfMark", "Apache License 2.0"),
        LibraryModel("Gson", "Apache License 2.0"),
        LibraryModel("Guava", "Apache License 2.0"),
        LibraryModel("Insetter", "Apache License 2.0"),
        LibraryModel("Koin", "Apache License 2.0"),
        LibraryModel("Konfetti", "ISC License"),
        LibraryModel("Kotlin, Coroutines, Serialization", "Apache License 2.0"),
        LibraryModel("KPermissions", "Apache License 2.0"),
        LibraryModel("Material Components, Material Icons", "Apache License 2.0"),
        LibraryModel("Moshi", "Apache License 2.0"),
        LibraryModel("OkHttp", "Apache License 2.0. Public Suffix List: Mozilla Public License 2.0"),
        LibraryModel("Okio", "Apache License 2.0"),
        LibraryModel("Play Core", "Play Core Software Development Kit Terms of Service"),
        LibraryModel("Protocol Buffers", "BSD 3-Clause License"),
        LibraryModel("RE2/J", "Go License"),
        LibraryModel("Reactive Streams", "MIT No Attribution"),
        LibraryModel("RevenueCat", "MIT License"),
        LibraryModel("Shimmer", "BSD 2-Clause License"),
        LibraryModel("State Delegator", "MIT License"),
        LibraryModel("Stately", "Apache License 2.0"),
        LibraryModel("Ticker", "Apache License 2.0"),
        LibraryModel("Tink", "Apache License 2.0"),
    )
}
