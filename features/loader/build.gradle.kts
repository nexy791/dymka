plugins {
    id("com.android.library")
    id("org.jlleitschuh.gradle.ktlint")
}

android {
    namespace = "com.ribsky.loader"

    buildFeatures {
        viewBinding = true
    }
}
dependencies {

    implementation(project(":navigation"))
    implementation(project(":common"))
    implementation(project(":billing"))
    implementation(project(":domain"))
    implementation(project(":analytics"))
    implementation(project(":dialogs"))

    implementation(Deps.splashScreen)
}
