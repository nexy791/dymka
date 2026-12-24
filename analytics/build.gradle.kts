plugins {
    id("com.android.library")
    id("org.jlleitschuh.gradle.ktlint")
    id("org.jetbrains.kotlin.plugin.parcelize")
}

android {
    namespace = "com.ribsky.analytics"

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(project(":common"))
}
