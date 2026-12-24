plugins {
    id("com.android.library")
}

android {
    namespace = "com.ribsky.notes"

    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    implementation(project(":domain"))
    implementation(project(":navigation"))
    implementation(project(":common"))
    implementation(project(":analytics"))
    implementation(project(":dialogs"))
    implementation(project(mapOf("path" to ":billing")))
}