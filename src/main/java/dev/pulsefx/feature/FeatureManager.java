package dev.pulsefx.feature;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public final class FeatureManager {

    private static final List<Feature> FEATURES = new ArrayList<>();

    private FeatureManager() {
    }

    public static void registerDefaults() {
        if (!FEATURES.isEmpty()) {
            return;
        }

        // VISUALS
        add("Target ESP",
                "Подсвечивает сущность под прицелом.",
                "VISUALS");

        add("Attack Particle",
                "Частицы при атаке: Blood / Snow.",
                "VISUALS");

        add("World Particle",
                "Декоративные частицы вокруг игрока.",
                "VISUALS");

        add("Jump Circle",
                "Небольшое кольцо End Rod при приземлении.",
                "VISUALS");

        add("World Time",
                "Локальное время суток.",
                "VISUALS");

        add("Client Color",
                "Цветовая схема интерфейса PulseFX.",
                "VISUALS");

        // HUD
        add("HUD",
                "Ник, пинг, FPS, цель и время МСК.",
                "HUD");

        // RENDER
        add("No Fire",
                "Убирает огонь с экрана.",
                "RENDER");

        add("Tape Mouse",
                "Автоматическая атака сущностей под прицелом.",
                "RENDER");

        add("Item Cooldown",
                "Отдельное окно перезарядки предметов.",
                "RENDER");

        add("Friends",
                "Список друзей. Команды: /pulsefx friend add|remove|list.",
                "RENDER");

        // Default settings
        find("Target ESP").ifPresent(feature -> {
            feature.setMode("souls");
            feature.setAmount(2);
            feature.setSpeed(3);
        });

        find("Attack Particle").ifPresent(feature -> {
            feature.setMode("blood");
            feature.setAmount(18);
        });

        find("World Particle").ifPresent(feature -> {
            feature.setMode("snow");
            feature.setAmount(75);
            feature.setSpeed(3);
        });

        find("Jump Circle").ifPresent(feature -> {
            feature.setAmount(3);
            feature.setSize(1);
        });

        find("World Time").ifPresent(feature ->
                feature.setMode("day")
        );

        find("Client Color").ifPresent(feature ->
                feature.setMode("red")
        );

        find("Tape Mouse").ifPresent(feature ->
                feature.setIntervalTicks(10)
        );
    }

    private static void add(
            String name,
            String description,
            String category
    ) {
        FEATURES.add(new Feature(name, description, category));
    }

    public static List<Feature> all() {
        return Collections.unmodifiableList(FEATURES);
    }

    public static Optional<Feature> find(String name) {
        return FEATURES.stream()
                .filter(feature -> feature.name().equals(name))
                .findFirst();
    }
}
