plugins {
    id("com.android.library")
    id("org.jlleitschuh.gradle.ktlint")
}

android {
    namespace = "com.ribsky.permission"
}

dependencies {
    implementation(Deps.androidxAppCompat)
    implementation(Deps.androidxCore)
    implementation(Deps.material)
    implementation(Deps.kPermissions)
}
