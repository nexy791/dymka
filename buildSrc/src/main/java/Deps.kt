object Deps {

    object Versions {
        const val androidxAppCompat = "1.8.0"
        const val androidxCore = "1.20.0"
        const val material = "1.14.0"

        const val firebaseBom = "35.3.0"

        const val kotlin = "2.5.0"

        const val revenueCat = "11.10.1"

        const val credentials = "1.6.0"
        const val googleId = "1.2.1"

        const val coroutines = "1.11.0"

        const val room = "2.8.5"

        const val lifecycle = "2.11.1"

        const val koin = "4.2.2"

        const val dataStore = "1.3.0"
        const val crypto = "1.1.0"

        const val stateDelegator = "1.7"

        const val moshi = "1.15.2"

        const val navigation = "2.10.2"

        const val glide = "5.0.10"

        const val splashScreen = "1.2.0"

        const val progressCircle = "3.1.0"

        const val recyclerView = "1.4.0"

        const val shimmer = "0.5.0"

        const val konfetti = "2.2.0"

        const val kPermissions = "3.5.0"



        const val avatarView = "1.0.7"


        // Last version with the View API, 2.x is Compose only
        const val balloon = "1.7.6"



    }

    const val androidxAppCompat = "androidx.appcompat:appcompat:${Versions.androidxAppCompat}"
    const val androidxCore = "androidx.core:core-ktx:${Versions.androidxCore}"
    const val material = "com.google.android.material:material:${Versions.material}"

    const val firebaseBom = "com.google.firebase:firebase-bom:${Versions.firebaseBom}"
    const val firebaseAuth = "com.google.firebase:firebase-auth"
    const val firebaseDatabase = "com.google.firebase:firebase-database"
    const val firebaseFirestore = "com.google.firebase:firebase-firestore"
    const val firebaseStorage = "com.google.firebase:firebase-storage"
    const val firebaseMessaging = "com.google.firebase:firebase-messaging"
    const val firebaseCrashlytics = "com.google.firebase:firebase-crashlytics"
    const val firebaseAnalytics = "com.google.firebase:firebase-analytics"
    const val firebaseAppCheck = "com.google.firebase:firebase-appcheck"
    const val firebaseAppCheckPlayIntegrity =
        "com.google.firebase:firebase-appcheck-playintegrity"
    const val firebaseAppCheckDebug = "com.google.firebase:firebase-appcheck-debug"
    const val firebaseFunctions = "com.google.firebase:firebase-functions"
    const val firebaseRemoteConfig = "com.google.firebase:firebase-config"
    const val firebaseStorageUi = "com.firebaseui:firebase-ui-storage:10.0.0"


    const val roomRuntime = "androidx.room:room-runtime:${Versions.room}"
    const val roomKtx = "androidx.room:room-ktx:${Versions.room}"
    const val roomCompiler = "androidx.room:room-compiler:${Versions.room}"


    const val coroutinesAndroid =
        "org.jetbrains.kotlinx:kotlinx-coroutines-android:${Versions.coroutines}"
    const val coroutinesCore =
        "org.jetbrains.kotlinx:kotlinx-coroutines-core:${Versions.coroutines}"
    const val coroutinesPlayServices =
        "org.jetbrains.kotlinx:kotlinx-coroutines-play-services:${Versions.coroutines}"

    const val lifecycleLiveDataKtx =
        "androidx.lifecycle:lifecycle-livedata-ktx:${Versions.lifecycle}"
    const val lifecycleViewModelKtx =
        "androidx.lifecycle:lifecycle-viewmodel-ktx:${Versions.lifecycle}"
    const val lifecycleRuntimeKtx = "androidx.lifecycle:lifecycle-runtime-ktx:${Versions.lifecycle}"

    const val koin = "io.insert-koin:koin-android:${Versions.koin}"

    const val dataStore = "androidx.datastore:datastore-preferences:${Versions.dataStore}"

    // Only to take over the data of the versions up to 3.0.4
    const val crypto = "androidx.security:security-crypto:${Versions.crypto}"

    const val stateDelegator = "com.redmadrobot:state-delegator:${Versions.stateDelegator}"

    const val moshi = "com.squareup.moshi:moshi:${Versions.moshi}"
    const val moshiCodegen = "com.squareup.moshi:moshi-kotlin-codegen:${Versions.moshi}"
    const val moshiAdapters = "com.squareup.moshi:moshi-adapters:${Versions.moshi}"


    const val navigationFragmentKtx =
        "androidx.navigation:navigation-fragment-ktx:${Versions.navigation}"
    const val navigationUiKtx = "androidx.navigation:navigation-ui-ktx:${Versions.navigation}"
    const val navigationRuntimeKtx =
        "androidx.navigation:navigation-runtime-ktx:${Versions.navigation}"


    const val glide = "com.github.bumptech.glide:glide:${Versions.glide}"
    const val glideKsp = "com.github.bumptech.glide:ksp:${Versions.glide}"

    const val splashScreen = "androidx.core:core-splashscreen:${Versions.splashScreen}"

    const val progressCircle = "com.mikhaellopez:circularprogressbar:${Versions.progressCircle}"

    const val recyclerView = "androidx.recyclerview:recyclerview:${Versions.recyclerView}"

    const val shimmer = "com.facebook.shimmer:shimmer:${Versions.shimmer}"

    const val konfetti = "nl.dionsegijn:konfetti-xml:${Versions.konfetti}"

    const val kPermissions = "com.github.fondesa:kpermissions-coroutines:${Versions.kPermissions}"



    const val avatarView = "io.getstream:avatarview-glide:${Versions.avatarView}"


    const val balloon = "com.github.skydoves:balloon:${Versions.balloon}"



    const val revenueCat = "com.revenuecat.purchases:purchases:${Versions.revenueCat}"

    const val credentials = "androidx.credentials:credentials:${Versions.credentials}"
    const val credentialsPlayServices =
        "androidx.credentials:credentials-play-services-auth:${Versions.credentials}"
    const val googleId =
        "com.google.android.libraries.identity.googleid:googleid:${Versions.googleId}"

}
