plugins {
    id("com.android.library")
    id("org.jlleitschuh.gradle.ktlint")
}

android {
    namespace = "com.ribsky.feed"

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
    implementation(project(":features:auth"))
}
