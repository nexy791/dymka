import com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension

plugins {
    id("com.android.application")
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
    id("org.jlleitschuh.gradle.ktlint")
}

android {
    compileSdk = AppConfig.compileSdk

    defaultConfig {
        applicationId = "com.ribsky.dymka"
        minSdk = AppConfig.minSdk
        targetSdk = AppConfig.targetSdk
        versionCode = AppConfig.versionCode
        versionName = AppConfig.versionName
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Without the names from this file the crash reports cannot be read. It is sent to Firebase
            // only on request: ./gradlew bundleRelease -PuploadMapping
            configure<CrashlyticsExtension> {
                mappingFileUploadEnabled = providers.gradleProperty("uploadMapping").isPresent
            }
        }
    }

    buildFeatures {
        viewBinding = true
    }

    packaging {
        resources {
            // Files of the libraries that nothing reads at run time
            excludes += setOf(
                "**/*.proto",
                "**/*.kotlin_builtins",
                "DebugProbesKt.bin",
                "META-INF/androidx/**/LICENSE.txt",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    namespace = "com.ribsky.dymka"
}

dependencies {

    implementation(project(":data"))
    implementation(project(":domain"))
    implementation(project(":common"))
    implementation(project(":navigation"))
    implementation(project(":billing"))
    implementation(project(":features:bot"))
    implementation(project(":features:lesson"))
    implementation(project(":features:games"))
    implementation(project(":features:game"))
    implementation(project(":features:share"))
    implementation(project(":features:top"))
    implementation(project(":features:test"))
    implementation(project(":features:tests"))
    implementation(project(":features:lessons"))
    implementation(project(":features:settings"))
    implementation(project(":features:account"))
    implementation(project(":features:beta"))
    implementation(project(":features:feed"))
    implementation(project(":features:shop"))
    implementation(project(":features:auth"))
    implementation(project(":features:loader"))
    implementation(project(":features:intro"))
    implementation(project(":features:paywall"))
    implementation(project(":features:notes"))
    implementation(project(":dialogs"))
    implementation(project(":analytics"))
    implementation(project(":features:articles"))
    implementation(project(":features:article"))

    implementation(Deps.crypto)

    releaseImplementation(Deps.firebaseAppCheckPlayIntegrity)
    debugImplementation(Deps.firebaseAppCheckDebug)
}
