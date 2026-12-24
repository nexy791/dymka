plugins {
    id("com.android.library")
    id("com.google.devtools.ksp")
    id("org.jlleitschuh.gradle.ktlint")
}

android {
    namespace = "com.ribsky.data"
}
dependencies {

    implementation(project(":common"))
    implementation(project(":domain"))
    implementation(project(":billing"))

    ksp(Deps.roomCompiler)
    ksp(Deps.moshiCodegen)
}
