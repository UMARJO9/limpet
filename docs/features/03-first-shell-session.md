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
- [ ] 2. Клиент сессии и держатель: `SessionClient` (логи, буфер обмена, уведомление View об
  изменениях) и `SessionHolder` в `LimpetApplication` — проверка: `./gradlew assembleDebug`
- [ ] 3. Экран терминала: `TerminalScreen` с `AndroidView(TerminalView)`, `TerminalViewClient`
  (клавиатура по касанию, масштаб жестом), отступы под системные панели и клавиатуру; заглушка
  убрана — проверка на телефоне: виден prompt, `ls /system/bin` работает
- [ ] 4. Перезапуск после выхода: Enter после `[Process completed]` запускает новый shell —
  проверка на телефоне: `exit`, Enter, снова prompt
- [ ] 5. Поворот экрана: сессия и её вывод сохраняются — проверка на телефоне: вывести текст,
  повернуть экран, текст на месте и shell тот же (`echo $$` до и после)

## Заметки
