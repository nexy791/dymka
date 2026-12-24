plugins {
    id("com.android.library")
    id("org.jlleitschuh.gradle.ktlint")
}

android {
    namespace = "com.ribsky.billing"
}

dependencies {

    implementation(project(":core"))

    implementation(Deps.androidxCore)
    implementation(Deps.androidxAppCompat)
    implementation(Deps.material)

    api(Deps.revenueCat)

}
