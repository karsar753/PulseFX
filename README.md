# PulseFX

Клиентский визуальный мод-каркас для Minecraft Java 1.21.10 / Fabric / Java 21.

## Сборка
1. Установи JDK 21 и Gradle 8.14+.
2. Открой папку проекта в IntelliJ IDEA или выполни `gradle build`.
3. Готовый JAR появится в `build/libs/`.
4. GitHub Actions собирает проект при push; JAR можно скачать из Artifacts.

## Управление
- Right Shift — открыть/закрыть меню.
- ЛКМ по функции — включить/выключить.
- СКМ по выбранной функции, затем клавиша — назначить бинд; ESC снимает бинд.
- Назначенные бинды переключают состояние функций, когда меню закрыто.
- T — сменить тему.
- S — сохранить конфигурацию.
- `+` / `-` — размер; `,` / `.` — скорость; `[` / `]` — количество; M — тип эффекта. Для Target ESP переключает Souls / Client.
- При выбранном HUD: F1 — FPS, F2 — Ping, F3 — ник, F4 — активная цель.
- Колесо мыши — прокрутка списка функций.

## Реализованные визуальные эффекты
- **Target ESP** — орбитальные частицы вокруг сущности под прицелом; режимы Souls / Client; активная цель может отображаться в HUD.
- **China Hat** — конус из частиц над игроками, имена которых находятся в локальном списке Friends.
- **Jump Circle** — кольцо частиц при приземлении после прыжка.
- **Trails** — частицы за движущимся игроком.
- **Attack Particle** — всплеск частиц при атаке сущности; режимы Stars / Snow.
- **World Particle** — декоративные частицы вокруг игрока; режимы Stars / Snow.
- **Friends** — локальный список, сохраняемый в `config/pulsefx.json`.
- **HUD** — PFX, FPS, ник, пинг и активная цель; элементы можно переключать клавишами F1–F4 при выборе HUD в меню.

## Friends
Введи в чате:
- `/pulsefx friend add <ник>` — добавить друга.
- `/pulsefx friend remove <ник>` — удалить друга.
- `/pulsefx friend list` — показать список.

**Ограничения текущей реализации:** эффекты реализованы на ванильных частицах Minecraft, поэтому они намеренно лёгкие и не используют отдельные 3D-модели/шейдеры. China Hat рисуется только на добавленных друзьях. IP-адрес, Block Overlay и View Model в проект не входят.

Перед использованием в игре проект нужно собрать и протестировать на установленной связке Minecraft 1.21.10, Fabric Loader и Fabric API.


## v0.3.0 — визуальные эффекты

- Jump Circle теперь анимированно расширяется в течение нескольких тиков.
- China Hat формируется четырьмя вращающимися слоями частиц и отображается только над игроками из Friends.
- Target ESP получил орбитальные слои и дополнительный визуальный акцент; активная цель по-прежнему доступна HUD.
- Attack Particle и World Particle используют комбинированный sparkle-эффект для режима Stars и снежинки для Snow.
- Trails получили более плотный чередующийся след.

Примечание: эффекты реализованы через систему частиц Minecraft. Это не отдельные кастомные шейдеры или геометрические 3D-модели. Сборка требует проверки в Gradle-среде с загрузкой зависимостей Fabric.


## v0.4.0 — Hit Sounds

- Added the **Hit Sounds** toggle in the Combat category.
- Four sound styles: `classic`, `pop`, `bell`, and `click` (cycle with **M** while selected).
- **Size** controls volume; **Speed** controls pitch.
- Hit sounds are disabled by default and can be enabled from the feature list.
- No animated/smooth menu transitions were added.

Note: the Fabric attack callback is client-side attack feedback; depending on server behavior, this can sound on an attack attempt rather than only after server-confirmed damage.


## Hit Sounds — выбор через меню

Открой меню PulseFX клавишей Right Shift, выбери `Hit Sounds` в списке функций и нажми одну из четырёх кнопок в панели настроек: `Classic`, `Pop`, `Bell` или `Click`. Активный вариант подсвечивается цветом текущей темы и автоматически сохраняется в `config/pulsefx.json`. Переключение пресета клавишей `M` для Hit Sounds отключено.

Громкость и высота тона по-прежнему настраиваются общими клавишами размера (`+` / `-`) и скорости (`,` / `.`).

## Сборка JAR

В репозитории настроен GitHub Actions workflow (`Build PulseFX`). После push или ручного запуска workflow соберёт мод командой `gradle build` и опубликует JAR как артефакт `PulseFX-build`. Локальная сборка: `gradle build` при установленной Java 21 и Gradle 8.14.3.


## Current implementation notes

- HUD can be dragged while the chat screen is open; its X/Y coordinates are persisted in `config/pulsefx.json`.
- HUD rows are individually toggled through the HUD feature's stored flags; the blank spacer after Target is intentional.
- China Hat particle ring uses Bubble + Water particles and is shown over locally listed friends.
- Jump Circle uses Flame + Lava particles on landing after a jump.
- Target ESP mode cycles Souls/Scanner; World Particle cycles Snow/Stars/Bubble; World Time and Client Color modes cycle in the feature settings panel.
- The existing GitHub Actions workflow is the recommended compile check: push the source to GitHub and inspect the Fabric Loom build result.

## Feature update (ongoing)

- **No Fire** now cancels the vanilla first-person fire overlay through a client mixin.
- **Auto Fish** uses the bobber bite state and pulses the use key to reel in and recast after a short wait. Start by casting once with the feature enabled; keep a fishing rod in hand.
- **Client Display** adds a small ✦ marker to the local player's tab-list name when enabled. The client cannot reliably detect whether remote players have this mod without a server-side handshake, so this is a local indicator rather than a remote-mod detector.
- **Configs** supports saving a named snapshot: select Configs, press N, type a name, then Enter. Click a saved name in the panel to load it. Named files live in `config/pulsefx-configs/`.
- **Friends** panel shows the saved list and chat commands; use `/pulsefx friend add <nick>`, `/pulsefx friend remove <nick>`, or `/pulsefx friend list` to edit it.
- **China Hat** size 1–3 and height 1–5; particle design BUBBLE + WATER.
- **Target ESP** speed 1–10 and Souls/Scanner modes; the amount slider controls a 1–5 visual ghost density.
- **Jump Circle** size 1–3 and lifetime 2–5 seconds; FLAME + LAVA particles.
- **World Particle** Snow/Stars/Bubble, speed 1–10, amount 25–250 (rendering uses a per-tick cap to keep the client lightweight).
- **Tape Mouse** has a tick interval slider; one pulse is one client-side click attempt.
- **World Time** offers Morning/Day/Evening/Night as a local client-side time-of-day override.
- **Client Color** has nine color presets and applies to the menu and HUD accent.
- **HUD** has clickable nickname/ping/FPS/target switches in its settings panel; the empty spacer row remains after Target.

This source has not yet been built or tested in-game in this environment. The GitHub Actions Gradle build and then a Minecraft 1.21.10 Fabric test are still required before calling the release ready.
