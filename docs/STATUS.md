# Статус этапов

Отметки: `[x]` готово, `[ ]` не сделано, `[~]` в работе, `[!]` заблокировано (причина в строке).
Текущий этап помечен **(в работе)**.

## 0. Подготовка (в работе)
Критерий: CI собирает debug APK на каждый push.
- [x] README с целями, нон-целями и roadmap
- [x] План переведён в `docs/plan.md`, решения оформлены в `docs/decisions/`
- [~] Проверить имя limpet: GitHub-организация, Google Play, домен — `github.com/limpet` занят пользователем; репозиторий пока в личном аккаунте UMARJO9
- [x] Зафиксировать решения: имя пакета, лицензия, минимальный Android (ADR 0001–0003)
- [x] git-репозиторий, LICENSE (GPL-3.0-only), .gitignore
- [~] Репозиторий приложения: github.com/UMARJO9/limpet. Осталось: организация (по желанию) и форк termux-packages
- [ ] GitHub Actions: debug APK на каждый push
- [ ] Обзор ReTerminal, NeoTTY, Z2Term: что сделано, чего не повторять

## 1. Каркас терминала (готово, 2026-12-03)
Критерий: команды из `/system/bin` запускаются, сессия переживает поворот экрана и уход в фон.
(Было «`ls /system/bin` работает»: на Android 17 SELinux запрещает приложениям читать этот
каталог, см. `docs/features/03-first-shell-session.md`.)
- [x] Gradle-проект: Kotlin, Compose, Material 3, один модуль app (`docs/features/01-gradle-skeleton.md`, проверено на Android 17)
- [x] Перенести terminal-emulator, terminal-view и JNI `termux.c` (`docs/features/02-terminal-libraries.md`)
- [x] TerminalView в Compose через AndroidView (`docs/features/03-first-shell-session.md`)
- [x] TerminalSession с `/system/bin/sh`, TerminalSessionClient, TerminalViewClient (поворот экрана сессия переживает)
- [x] Foreground-сервис, держащий сессии (`docs/features/04-session-service.md`; сессия переживает уход в фон и `am kill`)
- [x] Экранная клавиатура и ряд Esc/Ctrl/Tab/стрелки (`docs/features/05-extra-keys.md`)
- [x] Несколько сессий и переключение (`docs/features/06-multiple-sessions.md`)

## 2. Свой bootstrap (targetSdk 28)
Критерий: `bash` и `apt --version` запускаются в приложении.
- [ ] Форк termux-packages, `TERMUX_APP__PACKAGE_NAME="app.limpet"`
- [ ] Выяснить, что делает `--android10` и нужен ли он для linker-режима
- [ ] Сборка bootstrap aarch64 (лог в файл)
- [ ] Установщик bootstrap в приложении (распаковка, симлинки, права)
- [ ] Окружение сессии: PREFIX, HOME, PATH, TMPDIR, LD_PRELOAD

## 3. Современный targetSdk
Критерий: bash, apt и скрипты с shebang работают на двух физических устройствах.
- [ ] Поднять targetSdk
- [ ] termux-exec в режиме system linker
- [ ] Login shell через linker64
- [ ] Чек-лист: shebang, `apt install`, postinst dpkg, `/proc/self/exe`
- [ ] Два устройства, разные версии Android 11–16
- [ ] Сломанные пакеты — по issue на каждый

## GO / NO-GO после этапа 3
- [ ] Решение записано в `docs/decisions/`

## 4. Репозиторий пакетов
## 5. Фичи
## 6. Релиз
