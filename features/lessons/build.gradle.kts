plugins {
    id("com.android.library")
    id("org.jlleitschuh.gradle.ktlint")
}

android {
    namespace = "com.ribsky.lessons"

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

    implementation(Deps.avatarView)
    implementation(Deps.progressCircle)
}
