package dev.pulsefx.feature;

import java.util.*;

public final class FeatureManager {
    private static final List<Feature> FEATURES = new ArrayList<>();

    private FeatureManager() {}

    public static void registerDefaults() {
        if (!FEATURES.isEmpty()) return;

        add("Target ESP", "Подсвечивает сущность под прицелом.", "VISUALS");
        add("Attack Particle", "Частицы при атаке: Blood / Snow.", "VISUALS");
        add("World Particle", "Декоративные частицы вокруг игрока.", "VISUALS");
        add("Jump Circle", "Небольшое кольцо End Rod при приземлении.", "VISUALS");
        add("World Time", "Локальное время суток.", "VISUALS");
        add("Client Color", "Цветовая схема интерфейса PulseFX.", "VISUALS");

        add("HUD", "Ник, пинг, FPS, цель и время МСК.", "HUD");

        add("No Fire", "Убирает огонь с экрана.", "RENDER");
        add("Tape Mouse", "Автоматическая атака сущностей под прицелом.", "RENDER");
        add("Item Cooldown", "Отдельное окно перезарядки предметов.", "RENDER");
        add("Friends", "Список друзей. Команды: /pulsefx friend add|remove|list.", "RENDER");

        find("Target ESP").ifPresent(f -> {
            f.setMode("souls");
            f.setAmount(2);
            f.setSpeed(3);
        });

        find("Attack Particle").ifPresent(f -> {
            f.setMode("blood");
            f.setAmount(18);
        });

        find("World Particle").ifPresent(f -> {
            f.setMode("snow");
            f.setAmount(75);
            f.setSpeed(3);
        });

        find("Jump Circle").ifPresent(f -> {
            f.setAmount(3);
            f.setSize(1);
        });

        find("World Time").ifPresent(f -> f.setMode("day"));
        find("Client Color").ifPresent(f -> f.setMode("red"));
        find("Tape Mouse").ifPresent(f -> f.setIntervalTicks(10));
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
