plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.parcelize")
    id("org.jlleitschuh.gradle.ktlint")
}

android {
    namespace = "com.ribsky.bot"

    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    implementation(project(":common"))
    implementation(project(":navigation"))
    implementation(project(":analytics"))
    implementation(project(":domain"))
    implementation(project(":billing"))
    implementation(project(":dialogs"))
}
