# Код, перенесённый из других проектов

Каждый перенос — строка в таблице. Нужна для соблюдения лицензий и переноса исправлений из upstream.

| Дата | Откуда (репозиторий, путь) | Коммит upstream | Лицензия | Куда в Limpet | Что изменено |
|---|---|---|---|---|---|
| 2026-12-03 | termux/termux-app, `terminal-emulator/` (src, jni, tests, proguard-rules.pro) | `8629e632fcb95da272221be327db653fb24befe9` | Apache-2.0 | `terminal-emulator/` | Без изменений исходников; свой `build.gradle.kts` (arm64-v8a, NDK 30, без публикации в Maven) |
| 2026-12-03 | termux/termux-app, `terminal-view/` (src, res, proguard-rules.pro) | `8629e632fcb95da272221be327db653fb24befe9` | Apache-2.0 (включая файл AOSP `PopupWindowCompatGingerbread.java`) | `terminal-view/` | Без изменений исходников; свой `build.gradle.kts` (без публикации в Maven) |
