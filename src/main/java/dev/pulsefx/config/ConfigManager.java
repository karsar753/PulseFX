package dev.pulsefx.config;

import com.google.gson.*;
import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.friends.FriendsManager;
import dev.pulsefx.hud.PulseHud;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class ConfigManager {

    private static final File FILE = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("pulsefx.json")
            .toFile();

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private ConfigManager() {
    }

    public static void save() {
        JsonObject root = new JsonObject();

        // HUD positions
        root.addProperty("hudX", PulseHud.x());
        root.addProperty("hudY", PulseHud.y());

        root.addProperty("targetX", PulseHud.targetX());
        root.addProperty("targetY", PulseHud.targetY());

        root.addProperty("effectsX", PulseHud.effectsX());
        root.addProperty("effectsY", PulseHud.effectsY());

        root.addProperty("cooldownX", PulseHud.cooldownX());
        root.addProperty("cooldownY", PulseHud.cooldownY());

        // Features
        JsonObject features = new JsonObject();

        for (Feature feature : FeatureManager.all()) {
            JsonObject item = new JsonObject();

            item.addProperty("enabled", feature.enabled());
            item.addProperty("keyCode", feature.keyCode());

            item.addProperty("size", feature.size());
            item.addProperty("speed", feature.speed());
            item.addProperty("amount", feature.amount());
            item.addProperty("thickness", feature.thickness());

            item.addProperty("mode", feature.mode());
            item.addProperty("intervalTicks", feature.intervalTicks());

            item.addProperty("showFps", feature.showFps());
            item.addProperty("showPing", feature.showPing());
            item.addProperty("showName", feature.showName());
            item.addProperty("showTarget", feature.showTarget());
            item.addProperty("showMskTime", feature.showMskTime());

            features.add(feature.name(), item);
        }

        root.add("features", features);

        // Friends
        JsonArray friends = new JsonArray();

        for (String friend : FriendsManager.all()) {
            friends.add(friend);
        }

        root.add("friends", friends);

        // Write configuration
        try {
            File parent = FILE.getParentFile();

            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }

            try (Writer writer = new OutputStreamWriter(
                    new FileOutputStream(FILE),
                    StandardCharsets.UTF_8
            )) {
                GSON.toJson(root, writer);
            }

        } catch (IOException e) {
            System.err.println(
                    "[PulseFX] Config save failed: " + e.getMessage()
            );
        }
    }

    public static void load() {
        if (!FILE.exists()) {
            return;
        }

        try (Reader reader = new InputStreamReader(
                new FileInputStream(FILE),
                StandardCharsets.UTF_8
        )) {

            JsonElement parsed = JsonParser.parseReader(reader);

            if (!parsed.isJsonObject()) {
                return;
            }

            JsonObject root = parsed.getAsJsonObject();

            // HUD positions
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

            // Friends
            if (root.has("friends")
                    && root.get("friends").isJsonArray()) {

                List<String> names = new ArrayList<>();

                for (JsonElement element : root.getAsJsonArray("friends")) {
                    if (element.isJsonPrimitive()
                            && element.getAsJsonPrimitive().isString()) {
                        names.add(element.getAsString());
                    }
                }

                FriendsManager.replaceWith(names);
            }

            // Features
            if (!root.has("features")
                    || !root.get("features").isJsonObject()) {
                return;
            }

            JsonObject features = root.getAsJsonObject("features");

            for (Feature feature : FeatureManager.all()) {
                if (!features.has(feature.name())) {
                    continue;
                }

                JsonElement element = features.get(feature.name());

                if (!element.isJsonObject()) {
                    continue;
                }

                JsonObject item = element.getAsJsonObject();

                if (item.has("enabled")) {
                    feature.setEnabled(
                            item.get("enabled").getAsBoolean()
                    );
                }

                if (item.has("keyCode")) {
                    feature.setKeyCode(
                            item.get("keyCode").getAsInt()
                    );
                }

                if (item.has("size")) {
                    feature.setSize(
                            item.get("size").getAsDouble()
                    );
                }

                if (item.has("speed")) {
                    feature.setSpeed(
                            item.get("speed").getAsDouble()
                    );
                }

                if (item.has("amount")) {
                    feature.setAmount(
                            item.get("amount").getAsDouble()
                    );
                }

                if (item.has("thickness")) {
                    feature.setThickness(
                            item.get("thickness").getAsDouble()
                    );
                }

                if (item.has("mode")) {
                    feature.setMode(
                            item.get("mode").getAsString()
                    );
                }

                if (item.has("intervalTicks")) {
                    feature.setIntervalTicks(
                            item.get("intervalTicks").getAsInt()
                    );
                }

                if (item.has("showFps")) {
                    feature.setShowFps(
                            item.get("showFps").getAsBoolean()
                    );
                }

                if (item.has("showPing")) {
                    feature.setShowPing(
                            item.get("showPing").getAsBoolean()
                    );
                }

                if (item.has("showName")) {
                    feature.setShowName(
                            item.get("showName").getAsBoolean()
                    );
                }

                if (item.has("showTarget")) {
                    feature.setShowTarget(
                            item.get("showTarget").getAsBoolean()
                    );
                }

                if (item.has("showMskTime")) {
                    feature.setShowMskTime(
                            item.get("showMskTime").getAsBoolean()
                    );
                }
            }

        } catch (Exception e) {
            System.err.println(
                    "[PulseFX] Config load failed: " + e.getMessage()
            );
        }
    }
}
