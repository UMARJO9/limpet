// Terminal view library from termux-app (Apache-2.0), see README.md in this directory.
// Sources under src/ are kept as in upstream; only this build file is Limpet's own.
plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.termux.view"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        minSdk = 30
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        // Warnings inherited from upstream are kept in the baseline, so lint only reports new ones.
        baseline = file("lint-baseline.xml")
    }
}

dependencies {
    api(project(":terminal-emulator"))
    implementation(libs.androidx.annotation)
}
