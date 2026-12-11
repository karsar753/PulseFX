
package dev.pulsefx.feature;

import java.util.*;

public final class FeatureManager {
    private static final List<Feature> FEATURES = new ArrayList<>();

    private FeatureManager() {}

    public static void registerDefaults() {
        if (!FEATURES.isEmpty()) return;

        add("Target ESP",
                "Подсветка цели частицами Souls.",
                "VISUALS");

        add("Attack Particle",
                "Частицы при атаке.",
                "VISUALS");

        add("Hit Color",
                "Окрашивает игрока цветом Client Color при получении урона.",
                "VISUALS");

        add("World Particle",
                "Мировые частицы.",
                "VISUALS");

        add("China Hat",
                "Нимб из частиц над игроком и друзьями.",
                "VISUALS");

        add("Chunk Animation",
                "Анимация появления загруженных чанков.",
                "VISUALS");

        add("HUD",
                "Отображение ника, пинга и FPS.",
                "HUD");

        add("No Fire",
                "Убирает огонь с экрана.",
                "RENDER");

        add("No Fog",
                "Убирает туман в мире.",
                "RENDER");

        add("Swing Animation",
                "Изменяет анимацию взмаха предмета.",
                "RENDER");

        add("Client Color",
                "Цветовая тема интерфейса PulseFX.",
                "VISUALS");

        add("Jump Circle",
                "Круг при приземлении после прыжка.",
                "VISUALS");

        add("Friends",
                "Список друзей и их онлайн-статус.",
                "RENDER");

        add("Target Info",
                "Информация о выбранной цели.",
                "RENDER");

        add("Item Cooldown",
                "Перезарядка предметов из инвентаря.",
                "RENDER");

        add("Potions List",
                "Активные эффекты игрока и их время.",
                "RENDER");

        add("Armor Display",
                "Отдельное окно прочности и предметов брони.",
                "RENDER");

        add("View Model", "Настройка положения рук.", "RENDER");

        add("Fast EXP", "Ускоренное использование пузырьков опыта.", "RENDER");
        add("Zoom", "Приближение при удержании C.", "RENDER");
        add("Totem Tracker", "Уведомления о срабатывании тотема у игроков.", "RENDER");
        add("Auto Clicker", "Автоматическая атака с интервалом в тиках.", "RENDER");

        find("Target ESP").ifPresent(f -> {
            f.setMode("souls");
            f.setAmount(2.0);
            f.setSpeed(3.0);
        });

        find("World Particle").ifPresent(f -> {
            f.setMode("snow");
            f.setAmount(250);
            f.setSpeed(3);
        });

        find("Client Color").ifPresent(f -> f.setMode("red"));
        find("Swing Animation").ifPresent(f -> f.setMode("punch"));

        find("Jump Circle").ifPresent(f -> {
            f.setSize(1.0);
            f.setSpeed(1.0);
            f.setAmount(3.0);
        });

        find("China Hat").ifPresent(f -> {
            f.setMode("snow");
            f.setAmount(24);
            f.setSpeed(1.0);
            f.setSize(2.0);
        });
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
