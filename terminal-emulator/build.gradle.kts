// Terminal emulator library from termux-app (Apache-2.0), see README.md in this directory.
// Sources under src/ are kept as in upstream; only this build file is Limpet's own.
plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.termux.terminal"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }
    ndkVersion = libs.versions.ndk.get()

    defaultConfig {
        minSdk = 30

        externalNativeBuild {
            ndkBuild {
                // Same flags as upstream.
                cFlags += listOf(
                    "-std=c11", "-Wall", "-Wextra", "-Werror", "-Os",
                    "-fno-stack-protector", "-Wl,--gc-sections",
                )
            }
        }

        ndk {
            abiFilters += "arm64-v8a"
        }
    }

    externalNativeBuild {
        ndkBuild {
            path = file("src/main/jni/Android.mk")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    lint {
        // Warnings inherited from upstream are kept in the baseline, so lint only reports new ones.
        baseline = file("lint-baseline.xml")
        // arm64-v8a only for now (docs/decisions/0003-min-android.md).
        disable += "ChromeOsAbiSupport"
    }
}

dependencies {
    implementation(libs.androidx.annotation)
    testImplementation(libs.junit)
}
