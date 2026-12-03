# Фича: каркас Gradle-проекта

- Этап: 1 (каркас терминала)
- Статус: готово, кроме проверки на устройстве (см. заметки)
- Ветка: dev

## Цель
Пустое Compose-приложение `app.limpet` собирается командой `./gradlew assembleDebug`.
Устанавливается на arm64-устройство с Android 11+ и показывает экран Material 3. Терминала ещё нет — это следующие фичи.

Параметры: Gradle 9.9.3, AGP 9.5.3, Kotlin 2.5.0, Compose BOM 2026.12.00, JDK 21,
`minSdk 30`, `targetSdk 28` (временно, до этапа 3), `compileSdk 37.2`, ABI `arm64-v8a`.

## Шаги
Каждый шаг — один коммит. После шага проект собирается и ничего не сломано.

- [x] 1. Gradle wrapper, `settings.gradle.kts`, корневой `build.gradle.kts`, `gradle.properties`,
  каталог версий `gradle/libs.versions.toml` — проверка: `./gradlew help` проходит
- [x] 2. Модуль `app`: Android-приложение `app.limpet` (minSdk 30, targetSdk 28, arm64-v8a),
  манифест и пустая Activity без Compose — проверка: `./gradlew assembleDebug` даёт APK
- [x] 3. Jetpack Compose и Material 3: тема Limpet (светлая/тёмная, dynamic color) и экран-заглушка —
  проверка: `assembleDebug`; если подключён телефон — `adb install` и экран открывается
- [x] 4. Lint: настройка под временный targetSdk 28 и сборку только arm64 —
  проверка: `./gradlew lint testDebugUnitTest` проходит
- [x] 5. README: раздел Building (требования и команды сборки) — проверка: команды из README
  выполняются на чистом клоне

## Заметки
- Локально: JDK — Android Studio JBR 21, Android SDK — `%LOCALAPPDATA%\Android\Sdk`. Путь к SDK
  передаётся через `ANDROID_HOME`, `local.properties` не создаётся и не коммитится.
- GitHub Actions (сборка на каждый push) — отдельная фича, по решению владельца.
- AGP предупреждает «minSdkVersion (30) is greater than targetSdkVersion (28)» — это ожидаемо до
  этапа 3. Флаг подавления не ставим: он экспериментальный и сам выдаёт предупреждение.
- compileSdk поднят с 36 до 37.2: Compose BOM 2026.12.00 требует компиляции против API 37.
  На поведение приложения не влияет (это делает targetSdk). Нужна платформа SDK
  `platforms;android-37.2`.
- Шаг 3 на устройстве ещё не проверен: на Galaxy S948B (Android 17, API 37) `adb install`
  завершился без текста ошибки, и телефон отключился от adb. Повторить установку, когда телефон
  будет подключён; заодно проверить, что Android 17 ставит приложение с targetSdk 28.
- Unit-тест из шага 4 убран из плана: в каркасе нет логики, тест был бы пустышкой. Первые тесты —
  вместе с первой логикой (сборка окружения сессии, разбор `SYMLINKS.txt`).
- lint: отключены `ExpiredTargetSdkVersion` (вернуть на этапе 3) и `ChromeOsAbiSupport`
  (только arm64). Осталось предупреждение `MissingApplicationIcon` — иконка будет отдельной задачей.
- NDK для этой фичи не нужен; он понадобится при переносе JNI `termux.c`.
