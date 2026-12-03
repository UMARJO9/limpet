# Фича: первая сессия /system/bin/sh в TerminalView

- Этап: 1 (каркас терминала)
- Статус: в работе
- Ветка: dev

## Цель
Вместо экрана-заглушки приложение показывает терминал: `TerminalView` встроена в Compose через
`AndroidView`, в ней работает `/system/bin/sh`. По касанию открывается клавиатура, `ls /system/bin`
выводит список, сессия переживает поворот экрана. После `exit` нажатие Enter запускает новый shell.

Пункты `docs/STATUS.md`, которые закрывает фича: «TerminalView в Compose через AndroidView» и
«TerminalSession с `/system/bin/sh`, TerminalSessionClient, TerminalViewClient».

Где живёт сессия: в этой фиче — во временном держателе на уровне `Application`, чтобы пережить
поворот экрана. Следующая фича переносит владение сессиями в foreground-сервис (правило: сессии не
живут в Activity/ViewModel).

## Шаги
Каждый шаг — один коммит. После шага проект собирается и ничего не сломано.

- [x] 1. Окружение shell: `ShellEnvironment` собирает аргументы и переменные (`HOME` и `TMPDIR` от
  `filesDir`/`cacheDir`, `TERM`, `LANG`, системные `PATH`, `ANDROID_*`) — проверка: unit-тесты
  `./gradlew testDebugUnitTest`
- [x] 2. Клиент сессии и держатель: `SessionClient` (логи, буфер обмена, уведомление View об
  изменениях) и `SessionHolder` в `LimpetApplication` — проверка: `./gradlew assembleDebug`
- [x] 3. Экран терминала: `TerminalScreen` с `AndroidView(TerminalView)`, `TerminalViewClient`
  (клавиатура по касанию, масштаб жестом), отступы под системные панели и клавиатуру; заглушка
  убрана — проверка на телефоне: виден prompt, команды из `/system/bin` запускаются
- [ ] 4. Перезапуск после выхода: Enter после `[Process completed]` запускает новый shell —
  проверка на телефоне: `exit`, Enter, снова prompt
- [ ] 5. Поворот экрана: сессия и её вывод сохраняются — проверка на телефоне: вывести текст,
  повернуть экран, текст на месте и shell тот же (`echo $$` до и после)

## Заметки
- **`ls /system/bin` на Android 17 даёт `Permission denied`.** SELinux не даёт домену
  `untrusted_app_27` читать содержимое каталога `/system/bin`; запуск программ оттуда и
  `ls -l /system/bin/sh` работают, `ls /system` тоже. Критерий этапа 1 «`ls /system/bin` работает»
  на новых Android невыполним в буквальном виде — предложено заменить его на «команды из
  `/system/bin` запускаются» (решает владелец).
- Фон терминала: рендерер Termux не рисует клетки с фоном по умолчанию, поэтому фон View
  берётся из палитры эмулятора (при создании эмулятора и при смене цветов). Так же делает Termux.
- Ввод с клавиатуры (аппаратной или через `adb input`) выводит Android из touch mode, и система
  рисует поверх View в фокусе серую подсветку фокуса — отключено `defaultFocusHighlightEnabled`.
- Проверено на Galaxy S948B (Android 17): prompt `/system/bin/sh` в `files/home`, `HOME` и `TERM`
  верные, клавиатура открывается по касанию, терминал ужимается над ней.
