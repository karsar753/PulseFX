
package dev.pulsefx.feature;

import java.util.*;

public final class FeatureManager {

    // ФУНКЦИЯ PULSEFX: общий список всех функций клиента.
    private static final List<Feature> FEATURES = new ArrayList<>();

    // Запрет создания экземпляров FeatureManager.
    private FeatureManager() {}

    // ФУНКЦИЯ PULSEFX: регистрация стандартного списка функций.
    public static void registerDefaults() {
        if (!FEATURES.isEmpty()) return;

        // ФУНКЦИЯ Target ESP: подсветка выбранной цели.
        add("Target ESP", "Подсветка цели.", "VISUALS");

        // ФУНКЦИЯ Attack Particle: частицы при атаке.
        add("Attack Particle", "Частицы при атаке.", "VISUALS");

        // ФУНКЦИЯ Hit Color: окрашивание игрока при ударе.
        add("Hit Color", "Окрашивает игрока при ударе.", "VISUALS");

        // ФУНКЦИЯ World Particle: частицы в мире.
        add("World Particle", "Включает снег в мире.", "VISUALS");

        // ФУНКЦИЯ China Hat: нимб над игроком и друзьями.
        add("China Hat", "Нимб над игроком и друзьями.", "VISUALS");

        // ФУНКЦИЯ Item Physics: физика выброшенных предметов.
        add("Item Physics", "Физика выброшенных предметов.", "VISUALS");

        // ФУНКЦИЯ HUD: информация на экране.
        add("HUD", "Отображение ника, пинга, FPS, MSK, XYZ.", "HUD");

        // ФУНКЦИЯ No Fire: скрытие огня.
        add("No Fire", "Убирает огонь с экрана.", "RENDER");

        // ФУНКЦИЯ Client Color: цветовая тема PulseFX.
        add("Client Color", "Цветовая тема PulseFX.", "VISUALS");

        // ФУНКЦИЯ Jump Circle: круг при приземлении.
        add("Jump Circle", "Круг при приземлении.", "VISUALS");

        // ФУНКЦИЯ Friends: список друзей.
        add("Friends", "Список друзей.", "RENDER");

        // ФУНКЦИЯ Target Info: информация о выбранной цели.
        add("Target Info", "Информация о выбранной цели.", "RENDER");

        // ФУНКЦИЯ Item Cooldown: перезарядка предметов.
        add("Item Cooldown", "Перезарядка предметов из инвентаря.", "RENDER");

        // ФУНКЦИЯ Potions List: активные эффекты игрока.
        add("Potions List", "Активные эффекты игрока.", "RENDER");

        // ФУНКЦИЯ Armor Display: отдельное окно брони.
        add("Armor Display", "Отдельное окно брони.", "RENDER");

        // ФУНКЦИЯ Damage Indicator: отображение последнего нанесённого урона.
        add("Damage Indicator", "Показывает последний нанесённый урон.", "RENDER");

        // ФУНКЦИЯ View Model: настройка положения рук.
        add("View Model", "Настройка положения рук.", "RENDER");

        // ФУНКЦИЯ Fast EXP: ускоренное использование опыта.
        add("Fast EXP", "Ускоренное использование пузырьков опыта.", "RENDER");

        // ФУНКЦИЯ Zoom: приближение при удержании C.
        add("Zoom", "Приближение при удержании C.", "RENDER");

        // ФУНКЦИЯ Totem Tracker: уведомления о тотемах.
        add("Totem Tracker", "Уведомления о срабатывании тотема у игроков.", "RENDER");

        // ФУНКЦИЯ KILL TRACKER: отслеживание убийств игроков.
        add("Kill Tracker", "Отслеживает убийства игроков в радиусе 50 блоков.", "RENDER");

        // ФУНКЦИЯ Auto Clicker: автоматическая атака.
        add("Auto Clicker", "Автоматическая атака.", "RENDER");

        // НАСТРОЙКИ Target ESP: стандартные параметры.
        find("Target ESP").ifPresent(f -> {
            f.setMode("souls");
            f.setAmount(5.0);
            f.setSpeed(10.0);
        });

        // НАСТРОЙКИ World Particle: стандартные параметры.
        find("World Particle").ifPresent(f -> {
            f.setMode("snow");
            f.setAmount(500);
            f.setSpeed(3);
        });

        // НАСТРОЙКИ Client Color: стандартный цвет.
        find("Client Color").ifPresent(f -> f.setMode("red"));

        // НАСТРОЙКИ Jump Circle: стандартные параметры.
        find("Jump Circle").ifPresent(f -> {
            f.setSize(1.0);
            f.setSpeed(1.0);
            f.setAmount(5.0);
        });

        // НАСТРОЙКИ China Hat: стандартные параметры.
        find("China Hat").ifPresent(f -> {
            f.setMode("snow");
            f.setAmount(50);
            f.setSpeed(1.0);
            f.setSize(3.0);
        });
    }

    // ФУНКЦИЯ PULSEFX: добавление функции в общий список.
    private static void add(String name, String description, String category) {
        if (FEATURES.stream().noneMatch(f -> f.name().equalsIgnoreCase(name))) {
            FEATURES.add(new Feature(name, description, category));
        }
    }

    // ФУНКЦИЯ PULSEFX: получение всех зарегистрированных функций.
    public static List<Feature> all() {
        return Collections.unmodifiableList(FEATURES);
    }

    // ФУНКЦИЯ PULSEFX: поиск функции по названию.
    public static Optional<Feature> find(String name) {
        return FEATURES.stream()
                .filter(f -> f.name().equals(name))
                .findFirst();
    }
}
