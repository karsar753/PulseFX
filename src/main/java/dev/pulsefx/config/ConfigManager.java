package dev.pulsefx.config;

import com.google.gson.*;
import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.friends.FriendsManager;
import dev.pulsefx.hud.PulseHud;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public final class ConfigManager {
    private static final File FILE = FabricLoader.getInstance().getConfigDir().resolve("pulsefx.json").toFile();
    public static String theme = "Красно-чёрная";
    private ConfigManager() {}

    public static void save() {
        JsonObject root = new JsonObject();
        root.addProperty("theme", theme);
        root.addProperty("hudX", PulseHud.x());
        root.addProperty("hudY", PulseHud.y());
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
            features.add(f.name(), item);
        }
        root.add("features", features);
        JsonArray friends = new JsonArray();
        for (String friend : FriendsManager.all()) friends.add(friend);
        root.add("friends", friends);
        FILE.getParentFile().mkdirs();
        try (Writer w = new OutputStreamWriter(new FileOutputStream(FILE), StandardCharsets.UTF_8)) {
            new GsonBuilder().setPrettyPrinting().create().toJson(root, w);
        } catch (IOException e) { System.err.println("[PulseFX] Config save failed: " + e.getMessage()); }
    }


    private static File namedDirectory() {
        File dir = FabricLoader.getInstance().getConfigDir().resolve("pulsefx-configs").toFile();
        dir.mkdirs();
        return dir;
    }

    /** Saves the current full configuration under a user supplied name. */
    public static boolean saveNamed(String name) {
        String safe = safeName(name);
        if (safe.isEmpty()) return false;
        save();
        File target = new File(namedDirectory(), safe + ".json");
        try { Files.copy(FILE.toPath(), target.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING); return true; }
        catch (IOException e) { System.err.println("[PulseFX] Named config save failed: " + e.getMessage()); return false; }
    }

    /** Loads a named config through the same parser as the main config. */
    public static boolean loadNamed(String name) {
        String safe = safeName(name);
        File source = new File(namedDirectory(), safe + ".json");
        if (safe.isEmpty() || !source.isFile()) return false;
        try { Files.copy(source.toPath(), FILE.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING); load(); save(); return true; }
        catch (IOException e) { System.err.println("[PulseFX] Named config load failed: " + e.getMessage()); return false; }
    }

    public static List<String> namedConfigs() {
        File[] files = namedDirectory().listFiles((dir, file) -> file.toLowerCase(java.util.Locale.ROOT).endsWith(".json"));
        List<String> names = new ArrayList<>();
        if (files != null) for (File file : files) names.add(file.getName().substring(0, file.getName().length() - 5));
        names.sort(String.CASE_INSENSITIVE_ORDER);
        return names;
    }

    private static String safeName(String name) {
        if (name == null) return "";
        String safe = name.trim().replaceAll("[^a-zA-Z0-9А-Яа-яЁё _-]", "");
        if (safe.length() > 32) safe = safe.substring(0, 32);
        return safe.trim();
    }

    public static void load() {
        if (!FILE.exists()) return;
        try (Reader r = new InputStreamReader(new FileInputStream(FILE), StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(r).getAsJsonObject();
            if (root.has("theme")) theme = root.get("theme").getAsString();
            if (root.has("hudX") && root.has("hudY")) PulseHud.setPosition(root.get("hudX").getAsInt(), root.get("hudY").getAsInt());
            if (root.has("friends") && root.get("friends").isJsonArray()) {
                java.util.List<String> names = new java.util.ArrayList<>();
                for (JsonElement e : root.getAsJsonArray("friends")) if (e.isJsonPrimitive()) names.add(e.getAsString());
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
            }
            FeatureManager.find("Target ESP").ifPresent(f -> { f.setAmount(Math.max(1, Math.min(5, f.amount()))); f.setSpeed(Math.max(1, Math.min(10, f.speed()))); });
            FeatureManager.find("China Hat").ifPresent(f -> { f.setSize(Math.max(1, Math.min(3, f.size()))); f.setThickness(Math.max(1, Math.min(5, f.thickness()))); });
            FeatureManager.find("Jump Circle").ifPresent(f -> { f.setSize(Math.max(1, Math.min(3, f.size()))); f.setAmount(Math.max(2, Math.min(5, f.amount()))); });
            FeatureManager.find("World Particle").ifPresent(f -> { f.setAmount(Math.max(25, Math.min(250, f.amount()))); f.setSpeed(Math.max(1, Math.min(10, f.speed()))); });
        } catch (Exception e) { System.err.println("[PulseFX] Config load failed: " + e.getMessage()); }
    }
}
