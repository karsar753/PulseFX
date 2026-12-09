package dev.pulsefx.config;

import com.google.gson.*;
import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.friends.FriendsManager;
import dev.pulsefx.hud.PulseHud;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.charset.StandardCharsets;

public final class ConfigManager {
    private static final File FILE = FabricLoader.getInstance().getConfigDir().resolve("pulsefx.json").toFile();

    private ConfigManager() {}

    public static void save() {
        JsonObject root = new JsonObject();
        root.addProperty("hudX", PulseHud.x());
        root.addProperty("hudY", PulseHud.y());
        root.addProperty("targetX", PulseHud.targetX());
        root.addProperty("targetY", PulseHud.targetY());
        root.addProperty("effectsX", PulseHud.effectsX());
        root.addProperty("effectsY", PulseHud.effectsY());
        root.addProperty("cooldownX", PulseHud.cooldownX());
        root.addProperty("cooldownY", PulseHud.cooldownY());

        JsonObject features = new JsonObject();

        for (Feature f : FeatureManager.all()) {
            JsonObject item = new JsonObject();
            item.addProperty("enabled", f.enabled());
            item.addProperty("keyCode", f.keyCode());
            item.addProperty("size", f.size());
            item.addProperty("speed", f.speed());
            item.addProperty("amount", f.amount());
            item.addProperty("thickness", f.thickness());
            item.addProperty("mode", f.mode());
            item.addProperty("intervalTicks", f.intervalTicks());
            item.addProperty("showFps", f.showFps());
            item.addProperty("showPing", f.showPing());
            item.addProperty("showName", f.showName());
            item.addProperty("showTarget", f.showTarget());
            item.addProperty("showMskTime", f.showMskTime());

            features.add(f.name(), item);
        }

        root.add("features", features);

        JsonArray friends = new JsonArray();
        for (String friend : FriendsManager.all()) {
            friends.add(friend);
        }

        root.add("friends", friends);
        FILE.getParentFile().mkdirs();

        try (Writer w = new OutputStreamWriter(
                new FileOutputStream(FILE),
                StandardCharsets.UTF_8
        )) {
            new GsonBuilder()
                    .setPrettyPrinting()
                    .create()
                    .toJson(root, w);
        } catch (IOException e) {
            System.err.println("[PulseFX] Config save failed: " + e.getMessage());
        }
    }

    public static void load() {
        if (!FILE.exists()) return;

        try (Reader r = new InputStreamReader(
                new FileInputStream(FILE),
                StandardCharsets.UTF_8
        )) {
            JsonObject root = JsonParser.parseReader(r).getAsJsonObject();

            if (root.has("hudX") && root.has("hudY")) {
                PulseHud.setPosition(
                        root.get("hudX").getAsInt(),
                        root.get("hudY").getAsInt()
                );
            }

            if (root.has("targetX") && root.has("targetY")) {
                PulseHud.setTargetPosition(
                        root.get("targetX").getAsInt(),
                        root.get("targetY").getAsInt()
                );
            }

            if (root.has("effectsX") && root.has("effectsY")) {
                PulseHud.setEffectsPosition(
                        root.get("effectsX").getAsInt(),
                        root.get("effectsY").getAsInt()
                );
            }

            if (root.has("cooldownX") && root.has("cooldownY")) {
                PulseHud.setCooldownPosition(
                        root.get("cooldownX").getAsInt(),
                        root.get("cooldownY").getAsInt()
                );
            }

            if (root.has("friends") && root.get("friends").isJsonArray()) {
                java.util.List<String> names = new java.util.ArrayList<>();

                for (JsonElement e : root.getAsJsonArray("friends")) {
                    if (e.isJsonPrimitive()) {
                        names.add(e.getAsString());
                    }
                }

                FriendsManager.replaceWith(names);
            }

            if (!root.has("features")) return;

            JsonObject features = root.getAsJsonObject("features");

            for (Feature f : FeatureManager.all()) {
                if (!features.has(f.name())) continue;

                JsonObject item = features.getAsJsonObject(f.name());

                if (item.has("enabled")) f.setEnabled(item.get("enabled").getAsBoolean());
                if (item.has("keyCode")) f.setKeyCode(item.get("keyCode").getAsInt());
                if (item.has("size")) f.setSize(item.get("size").getAsDouble());
                if (item.has("speed")) f.setSpeed(item.get("speed").getAsDouble());
                if (item.has("amount")) f.setAmount(item.get("amount").getAsDouble());
                if (item.has("thickness")) f.setThickness(item.get("thickness").getAsDouble());
                if (item.has("mode")) f.setMode(item.get("mode").getAsString());
                if (item.has("intervalTicks")) f.setIntervalTicks(item.get("intervalTicks").getAsInt());
                if (item.has("showFps")) f.setShowFps(item.get("showFps").getAsBoolean());
                if (item.has("showPing")) f.setShowPing(item.get("showPing").getAsBoolean());
                if (item.has("showName")) f.setShowName(item.get("showName").getAsBoolean());
                if (item.has("showTarget")) f.setShowTarget(item.get("showTarget").getAsBoolean());
                if (item.has("showMskTime")) f.setShowMskTime(item.get("showMskTime").getAsBoolean());
            }

            FeatureManager.find("Target ESP").ifPresent(f -> {
                if (!f.mode().equalsIgnoreCase("souls")) {
                    f.setMode("souls");
                }
            });

            FeatureManager.find("Attack Particle").ifPresent(f -> {
                if (!f.mode().equalsIgnoreCase("blood")
                        && !f.mode().equalsIgnoreCase("snow")) {
                    f.setMode("blood");
                }
            });

            FeatureManager.find("World Particle").ifPresent(f -> {
                if (!f.mode().equalsIgnoreCase("snow")
                        && !f.mode().equalsIgnoreCase("end_rod")) {
                    f.setMode("end_rod");
                }
            });

        } catch (Exception e) {
            System.err.println("[PulseFX] Config load failed: " + e.getMessage());
        }
    }
}
