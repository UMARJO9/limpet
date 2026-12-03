plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "app.limpet"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "app.limpet"
        minSdk = 30
        // Kept at 28 until stage 3: programs from the app's data directory may only be executed
        // directly with targetSdk <= 28. Stage 3 raises it and switches to the system linker.
        targetSdk = 28
        versionCode = 1
        versionName = "0.1.0-dev"

        ndk {
            abiFilters += "arm64-v8a"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    lint {
        // targetSdk is 28 on purpose until stage 3, and the app is not published on Google Play
        // before then. Remove this line when targetSdk is raised in stage 3.
        disable += "ExpiredTargetSdkVersion"
        // arm64-v8a only for now (docs/decisions/0003-min-android.md).
        disable += "ChromeOsAbiSupport"
    }
}

dependencies {
    implementation(project(":terminal-view"))

    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
}
