# Limpet

A modern, open-source terminal and Linux environment for Android. No root required.

> **Status: pre-alpha.** Limpet is at the planning stage. Nothing here is usable yet. This README describes where the project is going, not what it does today.

## Why another terminal?

[Termux](https://github.com/termux/termux-app) proved that a real Linux userland can live inside an Android app. Limpet builds on that work and aims to fix things that are hard to change in a project with Termux's age and install base:

- **One codebase that targets current Android.** Termux's main build still targets SDK 28 so that it can execute binaries from app data, and its Google Play build lives in a separate codebase. Limpet targets a current SDK from day one and runs programs through the system linker.
- **One app instead of a set of plugins.** Android API access, boot scripts, styling and widgets are part of the app, not separate APKs that must share a signing key.
- **A UI that needs no config files.** Material 3, a real settings screen, better text selection, mouse and hardware-keyboard support, and screen-reader accessibility.

## Non-goals

- **Not a fork or drop-in replacement of Termux.** Limpet has its own package name and prefix. It installs side by side with Termux and cannot use Termux's package repository.
- **No package parity with Termux.** Limpet starts with a small, curated set of packages and grows from there.
- **No root features and no virtual machine.** Programs run as the app's own user, directly on the device.

## How it works

| Layer | Approach |
|---|---|
| App | Kotlin, Jetpack Compose, Material 3 |
| Terminal emulation | `terminal-emulator` and `terminal-view` from Termux (Apache 2.0) |
| Userland | Packages built with the [termux-packages](https://github.com/termux/termux-packages) build system for Limpet's own prefix |
| Program execution | `termux-exec` in system-linker mode, which works under Android's W^X restriction on app data |
| Distribution | GitHub Releases first, F-Droid and Google Play later |

Package name: `app.limpet`
Prefix: `/data/data/app.limpet/files/usr`

## Requirements

- Android 11 or newer (API 30+)
- arm64 devices first; other architectures later

## Roadmap

| Phase | Goal | Status |
|---|---|---|
| 0. Foundations | Package name, license, repository, CI | In progress |
| 1. Terminal skeleton | Compose app with a working `/system/bin/sh` session | Done |
| 2. Bootstrap | Own minimal userland: bash, coreutils, apt | Planned |
| 3. Modern target SDK | Phase 2 userland working on a current `targetSdk` | Planned |
| 4. Package repository | CI-built apt repository with the most-used packages | Planned |
| 5. Beyond Termux | Built-in integrations, settings UI, selection, mouse, accessibility | Planned |
| 6. Public release | F-Droid and Google Play | Planned |

After phase 3 the project gets a go/no-go review: if a usable shell with packages does not run reliably on a current `targetSdk`, the approach is reconsidered before more work goes in.

## Building

The app is an early skeleton: a terminal with the Android system shell (`/system/bin/sh`), several sessions, extra keys and a foreground service. There is no own userland (bash, apt) yet.

Requirements:

- JDK 17 or newer (the JDK bundled with Android Studio works)
- Android SDK with the `android-37.2` platform: `sdkmanager "platforms;android-37.2"`
- `ANDROID_HOME` set to the SDK path, or `sdk.dir` in a `local.properties` file

```sh
./gradlew assembleDebug            # app/build/outputs/apk/debug/app-debug.apk
./gradlew lint testDebugUnitTest   # checks
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The APK runs on arm64 devices with Android 11 or newer.

## Contributing

It is too early for code contributions. Ideas, use cases and feedback on the roadmap are welcome in the issue tracker.

Development happens on the `dev` branch; open pull requests against `dev`. The `main` branch is updated only through pull requests from `dev`.

## License

[GPL-3.0-only](LICENSE), the same license as the Termux app, so that code can be shared in both directions. The bundled terminal libraries stay under Apache 2.0.

## Acknowledgements

Limpet stands on the work of the [Termux](https://termux.dev) project and of [Terminal Emulator for Android](https://github.com/jackpal/Android-Terminal-Emulator), which the Termux terminal libraries are based on.

Limpet is an independent project and is not affiliated with or endorsed by Termux.
