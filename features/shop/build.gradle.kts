plugins {
    id("com.android.library")
    id("org.jlleitschuh.gradle.ktlint")
}

android {
    namespace = "com.ribsky.shop"

    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    implementation(project(":navigation"))
    implementation(project(":billing"))
    implementation(project(":common"))
    implementation(project(":dialogs"))
    implementation(project(":analytics"))
    implementation(project(":domain"))
}
