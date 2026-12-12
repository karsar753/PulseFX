
package dev.pulsefx.feature;

import java.util.*;

public final class FeatureManager {

    // ФУНКЦИЯ: общий список всех функций PulseFX.
    private static final List<Feature> FEATURES = new ArrayList<>();

    // ФУНКЦИЯ: запрет создания экземпляров FeatureManager.
    private FeatureManager() {}

    // ФУНКЦИЯ: регистрация стандартного списка функций клиента.
    public static void registerDefaults() {
        // Не регистрируем функции повторно.
        if (!FEATURES.isEmpty()) return;

        // ФУНКЦИЯ: Target ESP — подсветка выбранной цели.
        add("Target ESP",
                "Подсветка цели.",
                "VISUALS");

        // ФУНКЦИЯ: Attack Particle — частицы при атаке.
        add("Attack Particle",
                "Частицы при атаке.",
                "VISUALS");

        // ФУНКЦИЯ: Hit Color — окрашивание игрока при ударе.
        add("Hit Color",
                "Окрашивает игрока при ударе.",
                "VISUALS");

        // ФУНКЦИЯ: World Particle — частицы снега в мире.
        add("World Particle",
                "Включает снег в мире.",
                "VISUALS");

        // ФУНКЦИЯ: China Hat — нимб над игроком и друзьями.
        add("China Hat",
                "Нимб над игроком и друзьями.",
                "VISUALS");

        // ФУНКЦИЯ: Item Physics — физика выброшенных предметов.
        add("Item Physics",
                "Физика выброшенных предметов.",
                "VISUALS");

        // ФУНКЦИЯ: HUD — отображение информации на экране.
        add("HUD",
                "Отображение ника, пинга, FPS, MSK, XYZ.",
                "HUD");

        // ФУНКЦИЯ: No Fire — скрытие огня с экрана.
        add("No Fire",
                "Убирает огонь с экрана.",
                "RENDER");

        // ФУНКЦИЯ: Client Color — цветовая тема PulseFX.
        add("Client Color",
                "Цветовая тема PulseFX.",
                "VISUALS");

        // ФУНКЦИЯ: Jump Circle — круг при приземлении.
        add("Jump Circle",
                "Круг при приземлении.",
                "VISUALS");

        // ФУНКЦИЯ: Friends — список друзей.
        add("Friends",
                "Список друзей.",
                "RENDER");

        // ФУНКЦИЯ: Target Info — информация о выбранной цели.
        add("Target Info",
                "Информация о выбранной цели.",
                "RENDER");

        // ФУНКЦИЯ: Item Cooldown — перезарядка предметов.
        add("Item Cooldown",
                "Перезарядка предметов из инвентаря.",
                "RENDER");

        // ФУНКЦИЯ: Potions List — список активных эффектов.
        add("Potions List",
                "Активные эффекты игрока.",
                "RENDER");

        // ФУНКЦИЯ: Armor Display — отдельное окно брони.
        add("Armor Display",
                "Отдельное окно брони.",
                "RENDER");

        // ФУНКЦИЯ: View Model — настройка положения рук.
        add("View Model",
                "Настройка положения рук.",
                "RENDER");

        // ФУНКЦИЯ: Fast EXP — ускоренное использование пузырьков опыта.
        add("Fast EXP",
                "Ускоренное использование пузырьков опыта.",
                "RENDER");

        // ФУНКЦИЯ: Zoom — приближение при удержании C.
        add("Zoom",
                "Приближение при удержании C.",
                "RENDER");

        // ФУНКЦИЯ: Totem Tracker — уведомления о срабатывании тотема.
        add("Totem Tracker",
                "Уведомления о срабатывании тотема у игроков.",
                "RENDER");

        // ФУНКЦИЯ: Auto Clicker — автоматическая атака.
        add("Auto Clicker",
                "Автоматическая атака.",
                "RENDER");

        // НАСТРОЙКА: стандартные параметры Target ESP.
        find("Target ESP").ifPresent(f -> {
            f.setMode("souls");
            f.setAmount(5.0);
            f.setSpeed(10.0);
        });

        // НАСТРОЙКА: стандартные параметры World Particle.
        find("World Particle").ifPresent(f -> {
            f.setMode("snow");
            f.setAmount(500);
            f.setSpeed(3);
        });

        // НАСТРОЙКА: стандартный цвет Client Color.
        find("Client Color").ifPresent(f -> f.setMode("red"));

        // НАСТРОЙКА: стандартные параметры Jump Circle.
        find("Jump Circle").ifPresent(f -> {
            f.setSize(1.0);
            f.setSpeed(1.0);
            f.setAmount(5.0);
        });

        // НАСТРОЙКА: стандартные параметры China Hat.
        find("China Hat").ifPresent(f -> {
            f.setMode("snow");
            f.setAmount(50);
            f.setSpeed(1.0);
            f.setSize(3.0);
        });
    }

    // ФУНКЦИЯ: добавление новой функции в общий список.
    // Проверка не позволяет зарегистрировать одну функцию дважды.
    private static void add(String name, String description, String category) {
        if (FEATURES.stream().noneMatch(f -> f.name().equalsIgnoreCase(name))) {
            FEATURES.add(new Feature(name, description, category));
        }
    }

    // ФУНКЦИЯ: получение полного списка зарегистрированных функций.
    public static List<Feature> all() {
        return Collections.unmodifiableList(FEATURES);
    }

    // ФУНКЦИЯ: поиск функции по её названию.
    public static Optional<Feature> find(String name) {
        return FEATURES.stream()
                .filter(f -> f.name().equals(name))
                .findFirst();
    }
}
