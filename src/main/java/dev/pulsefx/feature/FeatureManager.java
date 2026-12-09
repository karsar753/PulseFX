
package dev.pulsefx.feature;

import java.util.*;

public final class FeatureManager {
    private static final List<Feature> FEATURES = new ArrayList<>();

    private FeatureManager() {}

    public static void registerDefaults() {
        if (!FEATURES.isEmpty()) return;

        add("Target ESP",
                "Подсвечивает цель частицами: Souls или Scanner.",
                "VISUALS");

        add("Attack Particle",
                "Частицы Snow при атаке.",
                "VISUALS");

        add("World Particle",
                "Мировые частицы Snow.",
                "VISUALS");

        add("China Hat",
                "Нимб из снежных частиц над игроком и друзьями.",
                "VISUALS");

        add("HUD",
                "Отображение ника, пинга и FPS.",
                "HUD");

        add("No Fire",
                "Убирает огонь с экрана.",
                "RENDER");

        add("Client Color",
                "Цветовая тема интерфейса PulseFX.",
                "VISUALS");

        add("Jump Circle",
                "Снежное кольцо при приземлении после прыжка.",
                "VISUALS");

        add("Friends",
                "Локальный список друзей. Команды: /pulsefx friend add|remove|list.",
                "RENDER");

        add("Target Info",
                "Показывает имя и здоровье выбранной цели.",
                "RENDER");

        add("Item Cooldown",
                "Показывает перезарядку предметов и атаки.",
                "RENDER");

        add("Potions List",
                "Показывает активные эффекты игрока и их время.",
                "RENDER");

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
        FEATURES.add(new Feature(name, description, category));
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
