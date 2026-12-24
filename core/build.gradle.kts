plugins {
    id("com.android.library")
}

android {
    namespace = "com.ribsky.core"
}

dependencies {

    api(Deps.androidxCore)
    api(Deps.androidxAppCompat)
    api(Deps.material)

    api(Deps.dataStore)
}