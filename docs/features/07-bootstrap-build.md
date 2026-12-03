# Фича: сборка bootstrap под app.limpet

- Этап: 2 (свой bootstrap, targetSdk 28)
- Статус: в работе
- Ветка: dev (в обоих репозиториях)

## Цель
В форке termux-packages (`UMARJO9/termux-packages`, локально `Documents/limpet-packages`) имя
пакета заменено на `app.limpet`, и GitHub Actions собирает из исходников bootstrap-архив для
aarch64: bash, coreutils, apt, dpkg и их зависимости под префикс
`/data/data/app.limpet/files/usr`. Архив и лог сборки — артефакты запуска.

Установщик архива в приложении — следующая фича.

## Ответ на открытый вопрос этапа 2: флаг `--android10`
Не нужен. В `scripts/build-bootstraps.sh` (коммит upstream `5cb94748`) флаг описан как «bootstrap
archives for Android 10+ for apk packaging system»: при нём в архив не попадают `apt` и метаданные
`dpkg` (`var/lib/dpkg/*`), а вместо `command-not-found` добавляется `proot` (строки 24, 174, 298,
408–433). Limpet ставит пакеты через apt, а запуск под W^X решает через системный линкер (этап 3),
поэтому собираем без флага.

## Шаги
Каждый шаг — один коммит (в репозитории, указанном в скобках). После шага всё собирается.

- [x] 1. (форк) `TERMUX_APP__PACKAGE_NAME="app.limpet"` в `scripts/properties.sh` и аудит остальных
  упоминаний `com.termux` в `scripts/` — проверка: `scripts/properties.sh` проходит свои проверки
  путей, `TERMUX__PREFIX` = `/data/data/app.limpet/files/usr`
- [x] 2. (форк) Workflow «Limpet bootstrap»: по запуску вручную и по push в `dev` собирает
  `build-bootstraps.sh --architectures aarch64` в Docker-образе Termux, лог в файл, архив и лог —
  артефакты; workflow upstream в форке отключены — проверка: workflow запускается
- [ ] 3. (форк) Довести сборку до зелёной: разобрать ошибки по логу, минимальные исправления — проверка:
  запуск зелёный, в артефактах `bootstrap-aarch64.zip`
- [ ] 4. (Limpet) Разбор архива: состав, размер, `SYMLINKS.txt`, префикс внутри бинарников —
  проверка: в `bin/bash` и `bin/apt` зашит `/data/data/app.limpet/files/usr`, нет `com.termux`

## Заметки
- Локально Docker нет, сборка — только в GitHub Actions (решение владельца).
- Сборка из исходников идёт долго; лимит одного запуска Actions — 6 часов. Если не уложимся —
  разбить на шаги (сначала пакеты, потом архив) с кэшем.
- Шаг 1: `TERMUX__PREFIX` = `/data/data/app.limpet/files/usr` (31 символ при лимите 90), проверки
  путей в `properties.sh` проходят. Остальные `com.termux` в `scripts/` оставлены намеренно:
  `TERMUX_REPO_*` описывает официальный репозиторий Termux (по нему сборка понимает, что наш префикс
  другой, и не берёт готовые пакеты Termux), `TERMUX_API_APP__*`/`TERMUX_AM_APP__*` — отдельные
  приложения Termux, `CGCT_*` — glibc-окружение вне bootstrap. `TERMUX_APP__NAMESPACE` (Java-namespace
  приложения Termux для утилит вроде `termux-open`) — вопрос этапа 5.
- Форк: `dev` — основная ветка, `master` защищён (PR, без force-push), git-хуки как в Limpet. Три
  скопированные из upstream ветки `dev/*` удалены в форке, чтобы создать `dev` (решение владельца).
- Шаг 2: workflow `.github/workflows/limpet_bootstrap.yml` в форке (коммит `f469ed1`). Образ
  сборщика собирается из `scripts/Dockerfile`: опубликованный образ Termux настроен на префикс
  `com.termux` (`setup-ubuntu.sh` создаёт каталоги по `TERMUX__PREFIX` при сборке образа). Все 11
  workflow upstream в форке отключены через API — без проверки репозитория `codeql`,
  `package_updates`, `golang_validation`, `zig_validation` запускались бы в форке. Первый запуск:
  https://github.com/UMARJO9/termux-packages/actions/runs/47090871311
