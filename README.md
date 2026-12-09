
# PulseFX

Клиентский визуальный мод для Minecraft Java 1.21.10 / Fabric / Java 21.

## Сборка
1. Установи JDK 21 и Gradle 8.14+.
2. Открой проект в IntelliJ IDEA или выполни `gradle build`.
3. Готовый JAR появится в `build/libs/`.

## Управление
- Right Shift — открыть/закрыть меню.
- ЛКМ по функции — включить/выключить.
- СКМ по функции, затем клавиша — назначить бинд; ESC снимает бинд.
- Назначенные бинды переключают функции, когда меню закрыто.
- S в меню — сохранить настройки.
- Колесо мыши — прокрутка списка.

## Функции
### VISUALS
- **Target ESP** — орбитальные частицы Souls вокруг сущности под прицелом.
- **Attack Particle** — частицы при атаке: Blood (красные пылевые частицы) / Snow.
- **World Particle** — декоративные частицы вокруг игрока: Snow / Blood Rain.
- **World Time** — локальные пресеты Morning / Day / Evening / Night. Выбранное время применяется при смене режима, а не переустанавливается каждый тик.
- **Client Color** — акцентные цвета интерфейса: Red, Blue, Yellow, Acid, White, Black, Burgundy, Orange, Ocean, Cyan и Beige.
- **Jump Circle** — анимированное снежное кольцо при приземлении после прыжка.

### HUD
- **HUD** — PFX, ник, FPS и Ping. Строки ника, FPS и Ping настраиваются отдельно. HUD можно перемещать мышью во время открытого чата.

### RENDER
- **No Fire** — убирает огненное наложение с экрана.
- **Friends** — локальный список друзей, используется командами ниже.

## Friends
- `/pulsefx friend add <ник>` — добавить друга.
- `/pulsefx friend remove <ник>` — удалить друга.
- `/pulsefx friend list` — показать список.

## Сохранение
Настройки функций, бинды, положение HUD и список Friends сохраняются в `config/pulsefx.json`. Именованные профили конфигураций не поддерживаются.

Эффекты используют стандартную систему частиц Minecraft. Перед релизом необходима сборка и проверка в Minecraft 1.21.10 с Fabric Loader и Fabric API.


## PulseFX 0.6.0 update

- Removed the Target ESP Scanner mode and simplified its settings.
- Renamed visual-effect controls and removed unused thickness controls from the menu.
- Added Russian Client Color names and the Friends online-list panel.
- Added chat-screen resizing for HUD and draggable information panels.
- Expanded Item Cooldown tracking to supported items found anywhere in the inventory.
- Added rounded rendering for the main menu, controls, HUD and information panels.
