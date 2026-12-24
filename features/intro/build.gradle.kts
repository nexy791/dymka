plugins {
    id("com.android.library")
}

android {
    namespace = "com.ribsky.intro"

    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    implementation(project(":domain"))
    implementation(project(":navigation"))
    implementation(project(":common"))
    implementation(project(":analytics"))
    implementation(project(":billing"))
    implementation(project(":dialogs"))

}