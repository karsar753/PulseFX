package dev.pulsefx.feature;

import java.util.*;

public final class FeatureManager {

    private static final List<Feature> FEATURES = new ArrayList<>();

    private FeatureManager() {}

    public static void registerDefaults() {
        if (!FEATURES.isEmpty()) return;

        add("Target ESP", "Подсветка цели.", "VISUALS");
        add("Attack Particle", "Частицы при атаке.", "VISUALS");
        add("Hit Color", "Окрашивает игрока при ударе.", "VISUALS");
        add("World Particle", "Включает снег в мире.", "VISUALS");
        add("China Hat", "Нимб над игроком и друзьями.", "VISUALS");
        add("Item Physics", "Физика выброшенных предметов.", "VISUALS");
        add("Item ESP", "Подсвечивает выброшенные предметы.", "VISUALS");
        add("Trails", "Оставляет визуальный след за игроком.", "VISUALS");
        add("Client Color", "Цветовая тема PulseFX.", "VISUALS");

        add("HUD", "Отображение ника, пинга, FPS, MSK, XYZ.", "HUD");

        add("No Fire", "Убирает огонь с экрана.", "RENDER");
        add("Custom Crosshair", "Настраиваемый прицел в центре экрана.", "RENDER");

        add("Jump Circle", "Круг при приземлении.", "VISUALS");

        add("Friends", "Список друзей.", "RENDER");
        add("Target Info", "Информация о выбранной цели.", "RENDER");
        add("Item Cooldown", "Перезарядка предметов из инвентаря.", "RENDER");
        add("Potions List", "Активные эффекты игрока.", "RENDER");
        add("Armor Display", "Отдельное окно брони.", "RENDER");

        add("View Model", "Настройка положения рук.", "RENDER");

        add("Fast EXP", "Ускоренное использование пузырьков опыта.", "RENDER");
        add("Zoom", "Приближение при удержании C.", "RENDER");
        add("Totem Tracker", "Уведомления о срабатывании тотема у игроков.", "RENDER");
        add("Kill Tracker", "Отслеживает убийства игроков.", "RENDER");
        add("Auto Clicker", "Автоматическое нажатие ЛКМ.", "RENDER");

        // OPTIMIZATION

        add("Particle Optimizer",
                "Оптимизирует отображение частиц.",
                "OPTIMIZATION");

        add("Entity Optimizer",
                "Оптимизирует отрисовку сущностей.",
                "OPTIMIZATION");

        add("Weather Optimizer",
                "Оптимизирует отрисовку дождя и снега.",
                "OPTIMIZATION");

        add("Animation Optimizer",
                "Уменьшает нагрузку от второстепенных анимаций.",
                "OPTIMIZATION");

        add("Smart Optimizer",
                "Оптимизирует отрисовку невидимых объектов.",
                "OPTIMIZATION");

        add("Chunk Optimizer",
                "Оптимизирует отрисовку чанков.",
                "OPTIMIZATION");

        add("FPS Optimizer",
                "Уменьшает лишнюю нагрузку на компьютер.",
                "OPTIMIZATION");

        add("Extreme FPS",
                "Применяет облегчённые настройки графики для повышения FPS.",
                "OPTIMIZATION");

        find("Target ESP").ifPresent(f -> {
            f.setMode("souls");
            f.setAmount(5.0);
            f.setSpeed(10.0);
        });

        find("World Particle").ifPresent(f -> {
            f.setMode("snow");
            f.setAmount(500);
            f.setSpeed(3);
        });

        find("Client Color").ifPresent(f -> f.setMode("red"));

        find("Jump Circle").ifPresent(f -> {
            f.setSize(1.0);
            f.setSpeed(1.0);
            f.setAmount(5.0);
        });

        find("China Hat").ifPresent(f -> {
            f.setMode("snow");
            f.setAmount(30);
            f.setSpeed(1.0);
            f.setSize(3.0);
        });

        find("Item ESP").ifPresent(f -> f.setMode("box"));

        find("Trails").ifPresent(f -> f.setMode("particles"));
    }

    private static void add(String name, String description, String category) {
        if (FEATURES.stream().noneMatch(f -> f.name().equalsIgnoreCase(name))) {
            FEATURES.add(new Feature(name, description, category));
        }
    }

    public static List<Feature> all() {
        return Collections.unmodifiableList(FEATURES);
    }

    public static Optional<Feature> find(String name) {
        return FEATURES.stream()
                .filter(f -> f.name().equals(name))
                .findFirst();
    }
}
