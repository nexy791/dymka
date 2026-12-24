plugins {
    id("com.android.library")
    id("org.jlleitschuh.gradle.ktlint")
}

android {
    namespace = "com.ribsky.loader"
    compileSdk = AppConfig.compileSdk

    defaultConfig {
        minSdk = AppConfig.minSdk
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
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
