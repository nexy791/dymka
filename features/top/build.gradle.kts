plugins {
    id("com.android.library")
    id("org.jlleitschuh.gradle.ktlint")
}

android {
    namespace = "com.ribsky.top"

    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(project(":navigation"))
    implementation(project(":common"))
    implementation(project(":domain"))
    implementation(project(":dialogs"))
    implementation(project(mapOf("path" to ":analytics")))
}
