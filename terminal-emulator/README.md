# terminal-emulator

VT100/xterm terminal emulator, terminal session and the JNI code (`src/main/jni/termux.c`) that
creates the pseudo-terminal and starts the child process.

## Origin and license

Copied from the `terminal-emulator` library of
[termux/termux-app](https://github.com/termux/termux-app/tree/8629e632fcb95da272221be327db653fb24befe9/terminal-emulator),
commit `8629e632fcb95da272221be327db653fb24befe9`. That library is based on
[Terminal Emulator for Android](https://github.com/jackpal/Android-Terminal-Emulator) and is
released under the Apache License 2.0, see [LICENSE](LICENSE).

The Java packages keep their upstream name `com.termux.terminal` so that fixes can be exchanged
with upstream. Every later change to these sources is recorded in
[`docs/UPSTREAM.md`](../docs/UPSTREAM.md).

Changes from upstream:

- `build.gradle.kts` replaces the upstream Groovy build file: arm64-v8a only, Limpet's SDK and NDK
  versions, no Maven publishing.
