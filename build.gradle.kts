import com.android.build.api.dsl.LibraryExtension

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    // Android Studio 2026.1.4 opens projects with AGP up to 9.4
    id("com.android.application") version "9.4.1" apply false
    id("com.android.library") version "9.4.1" apply false
    // AGP compiles Kotlin itself; this version also sets the compiler it uses.
    id("org.jetbrains.kotlin.jvm") version "2.5.0" apply false
    id("org.jetbrains.kotlin.plugin.parcelize") version "2.5.0" apply false
    id("com.google.devtools.ksp") version "2.3.16" apply false
    id("com.google.gms.google-services") version "4.6.0" apply false
    id("com.google.firebase.crashlytics") version "3.0.8" apply false
    id("org.jlleitschuh.gradle.ktlint") version "15.0.1" apply false
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}

// The same for every Android library, the file of a module only says what is its own
subprojects {
    plugins.withId("com.android.library") {
        extensions.configure<LibraryExtension> {
            compileSdk = AppConfig.compileSdk
            defaultConfig.minSdk = AppConfig.minSdk
            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_17
                targetCompatibility = JavaVersion.VERSION_17
            }
        }
    }
}
