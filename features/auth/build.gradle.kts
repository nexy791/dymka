plugins {
    id("com.android.library")
    id("org.jlleitschuh.gradle.ktlint")
}

android {
    namespace = "com.ribsky.auth"

    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    implementation(project(":navigation"))
    implementation(project(":common"))
    implementation(project(":domain"))
    implementation(project(":dialogs"))

    implementation(Deps.credentials)
    implementation(Deps.credentialsPlayServices)
    implementation(Deps.googleId)

    implementation(project(mapOf("path" to ":analytics")))
}
