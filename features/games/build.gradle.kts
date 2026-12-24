plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.parcelize")
    id("org.jlleitschuh.gradle.ktlint")
}

android {
    namespace = "com.ribsky.games"

    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    implementation(project(":common"))
    implementation(project(":navigation"))
    implementation(project(":domain"))
    implementation(project(":billing"))
    implementation(project(":dialogs"))
    implementation(project(":analytics"))
}
