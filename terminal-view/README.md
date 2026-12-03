# terminal-view

Android `View` that draws a terminal session from [`terminal-emulator`](../terminal-emulator) and
handles touch, scaling, keyboard input and text selection.

## Origin and license

Copied from the `terminal-view` library of
[termux/termux-app](https://github.com/termux/termux-app/tree/8629e632fcb95da272221be327db653fb24befe9/terminal-view),
commit `8629e632fcb95da272221be327db653fb24befe9`. That library is based on
[Terminal Emulator for Android](https://github.com/jackpal/Android-Terminal-Emulator) and is
released under the Apache License 2.0, see [LICENSE](LICENSE).
`support/PopupWindowCompatGingerbread.java` is from the Android Open Source Project, also
Apache 2.0, and keeps its own header.

The Java packages keep their upstream name `com.termux.view` so that fixes can be exchanged with
upstream. Every later change to these sources is recorded in
[`docs/UPSTREAM.md`](../docs/UPSTREAM.md).

Changes from upstream:

- `build.gradle.kts` replaces the upstream Groovy build file: Limpet's SDK versions, no Maven
  publishing, no unused test dependencies.
