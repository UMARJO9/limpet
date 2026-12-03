# Фича: перенос terminal-emulator и terminal-view

- Этап: 1 (каркас терминала)
- Статус: готово
- Ветка: dev

## Цель
Библиотеки терминала из termux-app лежат в репозитории как два Gradle-модуля и собираются вместе
с приложением: `:terminal-emulator` (эмулятор VT, сессия, JNI `termux.c` для PTY и запуска
процессов) и `:terminal-view` (Android View, которая рисует терминал). Unit-тесты эмулятора из
upstream проходят. Приложение зависит от `:terminal-view`, но пока ничего из неё не показывает —
это следующая фича.

Источник: termux/termux-app, коммит `8629e632fcb95da272221be327db653fb24befe9` (2026-09-26).
Лицензия библиотек — Apache-2.0 (основаны на Terminal Emulator for Android, см. `LICENSE.md`
termux-app). Java-пакеты `com.termux.terminal` и `com.termux.view` не переименовываются.

## Шаги
Каждый шаг — один коммит. После шага проект собирается и ничего не сломано.

- [x] 1. Модуль `:terminal-emulator`: исходники, JNI `termux.c` + `Android.mk` и unit-тесты как
  есть; свой `build.gradle.kts` (только arm64, NDK 30); текст Apache-2.0 и пометка об источнике;
  запись в `docs/UPSTREAM.md` — проверка: `./gradlew :terminal-emulator:assembleDebug
  :terminal-emulator:testDebugUnitTest`, в AAR есть `libtermux.so` для arm64-v8a
- [x] 2. Модуль `:terminal-view`: исходники и ресурсы как есть; свой `build.gradle.kts`; текст
  Apache-2.0 и пометка об источнике; запись в `docs/UPSTREAM.md` — проверка:
  `./gradlew :terminal-view:assembleDebug`
- [x] 3. Приложение зависит от `:terminal-view` — проверка: `./gradlew assembleDebug`, в APK есть
  `lib/arm64-v8a/libtermux.so`; приложение ставится и запускается на телефоне
- [x] 4. lint по всему проекту: для перенесённых модулей — baseline с текущими замечаниями
  upstream, чтобы ловить только новые — проверка: `./gradlew lint testDebugUnitTest` проходит

## Заметки
- NDK `30.0.16248370` нужно поставить в SDK: `sdkmanager "ndk;30.0.16248370"`.
- Сборка JNI остаётся на ndk-build (`Android.mk`), как в upstream.
- javac: `TerminalView.java` использует устаревшие API Android (как в upstream). Разобрать при
  адаптации TerminalView под Compose, не при переносе.
- Шаг 3 проверен на Galaxy S948B (Android 17): APK с `lib/arm64-v8a/libtermux.so` ставится,
  процесс стартует, падений нет. Экран был заблокирован, поэтому без скриншота; UI не менялся.
- lint baseline: `terminal-emulator` — 2 (`DiscouragedPrivateApi`, `DefaultLocale`),
  `terminal-view` — 23 (`ObsoleteSdkInt` ×22 — проверки версий ниже minSdk 30, `UseRequiresApi`).
  `DiscouragedPrivateApi` и `DefaultLocale` разобрать при адаптации библиотек.
