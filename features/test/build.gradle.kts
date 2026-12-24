plugins {
    id("com.android.library")
    id("org.jlleitschuh.gradle.ktlint")
}

android {
    namespace = "com.ribsky.test"

    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    implementation(project(":navigation"))
    implementation(project(":common"))
    implementation(project(":analytics"))
    implementation(project(":domain"))
    implementation(project(":billing"))
    implementation(project(":dialogs"))
    implementation("com.robinhood.ticker:ticker:2.0.4")

}
