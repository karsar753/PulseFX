package dev.pulsefx.feature;

import java.util.*;

public final class FeatureManager {
    private static final List<Feature> FEATURES = new ArrayList<>();
    private FeatureManager() {}

    public static void registerDefaults() {
        if (!FEATURES.isEmpty()) return;
        add("Target ESP", "Подсветка сущности под прицелом: Souls / Scanner.", "VISUALS");
        add("Attack Particle", "Частицы при атаке: Stars / Snow / Bubble.", "VISUALS");
        add("World Particle", "Декоративные частицы вокруг игрока: Stars / Snow / Bubble.", "VISUALS");
        add("HUD", "Отображение ника, пинга, FPS и активной цели.", "HUD");
        add("World Time", "Клиентское время суток.", "VISUALS");
        add("Client Color", "Цвет интерфейса PulseFX.", "VISUALS");
        add("China Hat", "Косметическая шляпа над игроками из списка Friends.", "VISUALS");
        add("Jump Circle", "Кольцо при приземлении после прыжка.", "VISUALS");
        add("No Fire", "Убирает огонь с экрана.", "RENDER");
        add("Tape Mouse", "Автоматическая атака с заданным интервалом.", "RENDER");
        add("Friends", "Локальный список друзей. Команды: /pulsefx friend add|remove|list.", "RENDER");
        add("Configs", "Сохранение и загрузка конфигурации PulseFX.", "RENDER");

        find("Target ESP").ifPresent(f -> { f.setMode("souls"); f.setAmount(2.0); f.setSpeed(3.0); });
        find("World Particle").ifPresent(f -> { f.setMode("snow"); f.setAmount(45); f.setSpeed(3); });
        find("World Time").ifPresent(f -> f.setMode("day"));
        find("Client Color").ifPresent(f -> f.setMode("red"));
        find("China Hat").ifPresent(f -> { f.setSize(1.0); f.setSpeed(1.0); f.setAmount(16.0); });
        find("Jump Circle").ifPresent(f -> { f.setSize(1.0); f.setSpeed(1.0); f.setAmount(3.0); });
        find("Tape Mouse").ifPresent(f -> f.setIntervalTicks(10));
    }

    private static void add(String name, String description, String category) {
        FEATURES.add(new Feature(name, description, category));
    }
    public static List<Feature> all() { return Collections.unmodifiableList(FEATURES); }
    public static Optional<Feature> find(String name) {
        return FEATURES.stream().filter(f -> f.name().equals(name)).findFirst();
    }
}
