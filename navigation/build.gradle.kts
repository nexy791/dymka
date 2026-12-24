plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.parcelize")
    id("org.jlleitschuh.gradle.ktlint")
}

android {
    namespace = "com.ribsky.navigation"
}

dependencies {

    implementation(project(":common"))
    implementation(project(":domain"))
    implementation(project(":billing"))
    implementation(project(":dialogs"))

    api(Deps.navigationFragmentKtx)
    api(Deps.navigationUiKtx)
    api(Deps.navigationRuntimeKtx)
    implementation(project(":analytics"))
}
