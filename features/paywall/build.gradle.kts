plugins {
    id("com.android.library")
}

android {
    namespace = "com.ribsky.paywall"

    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    implementation(project(":common"))
    implementation(project(":navigation"))
    implementation(project(":domain"))
    implementation(project(":dialogs"))
    implementation(project(":analytics"))

}