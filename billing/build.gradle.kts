plugins {
    id("com.android.library")
    id("org.jlleitschuh.gradle.ktlint")
}

android {
    namespace = "com.ribsky.billing"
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
}

dependencies {

    implementation(Deps.androidxCore)
    implementation(Deps.androidxAppCompat)
    implementation(Deps.material)

    api(Deps.revenueCat)

}
