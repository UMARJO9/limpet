plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "app.limpet"
    compileSdk = 36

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
}
