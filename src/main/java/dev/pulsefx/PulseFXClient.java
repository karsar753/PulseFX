package dev.pulsefx;

import dev.pulsefx.config.ConfigManager;
import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.gui.PulseScreen;
import dev.pulsefx.hud.PulseHud;
import dev.pulsefx.render.VisualEffects;
import dev.pulsefx.friends.FriendsManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import java.util.HashSet;
import java.util.Set;

public final class PulseFXClient implements ClientModInitializer {
    public static final String MOD_ID = "pulsefx";
    private static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
    private static KeyBinding menuKey;
    private static final Set<Integer> heldBinds = new HashSet<>();
    private static int tapeTicks;
    private static boolean tapePressed;
    private static String appliedWorldTimeMode = "";

    @Override
    public void onInitializeClient() {
        FeatureManager.registerDefaults();
        ConfigManager.load();
        VisualEffects.register();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
                ClientCommandManager.literal("pulsefx")
                        .then(ClientCommandManager.literal("friend")
                                .then(ClientCommandManager.literal("add").then(ClientCommandManager.argument("name", StringArgumentType.word()).executes(ctx -> {
                                    String name = StringArgumentType.getString(ctx, "name");
                                    boolean added = FriendsManager.add(name);
                                    ConfigManager.save();
                                    ctx.getSource().sendFeedback(Text.literal(added ? "[PulseFX] Friend added: " + name : "[PulseFX] Already in friend list."));
                                    return 1;
                                })))
                                .then(ClientCommandManager.literal("remove").then(ClientCommandManager.argument("name", StringArgumentType.word()).executes(ctx -> {
                                    String name = StringArgumentType.getString(ctx, "name");
                                    boolean removed = FriendsManager.remove(name);
                                    ConfigManager.save();
                                    ctx.getSource().sendFeedback(Text.literal(removed ? "[PulseFX] Friend removed: " + name : "[PulseFX] Friend not found."));
                                    return 1;
                                })))
                                .then(ClientCommandManager.literal("list").executes(ctx -> {
                                    ctx.getSource().sendFeedback(Text.literal("[PulseFX] Friends: " + String.join(", ", FriendsManager.all())));
                                    return 1;
                                }))))) ;
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pulsefx.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                CATEGORY
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world != null) {
                var worldTime = FeatureManager.find("World Time").orElse(null);
                if (worldTime == null || !worldTime.enabled()) {
                    appliedWorldTimeMode = "";
                } else if (!worldTime.mode().equalsIgnoreCase(appliedWorldTimeMode)) {
                    long localTime = switch (worldTime.mode().toLowerCase(java.util.Locale.ROOT)) {
                        case "morning" -> 1000L;
                        case "evening" -> 12000L;
                        case "night" -> 18000L;
                        default -> 6000L;
                    };
                    // Apply only when the selected preset changes; repeatedly resetting the clock caused flicker.
                    client.world.setTime(client.world.getTime(), localTime, false);
                    appliedWorldTimeMode = worldTime.mode();
                }
            } else {
                appliedWorldTimeMode = "";
            }

            var tape = FeatureManager.find("Tape Mouse").orElse(null);
            if (tape == null || !tape.enabled() || client.player == null || client.currentScreen != null) {
                client.options.attackKey.setPressed(false);
                tapePressed = false;
                tapeTicks = 0;
            } else if (tapePressed) {
                // Release after one tick so each interval produces a separate attack click.
                client.options.attackKey.setPressed(false);
                tapePressed = false;
            } else if (++tapeTicks >= tape.intervalTicks()) {
                tapeTicks = 0;
                client.options.attackKey.setPressed(true);
                tapePressed = true;
            }
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new PulseScreen());
                else if (client.currentScreen instanceof PulseScreen) client.setScreen(null);
            }
            if (client.getWindow() != null && client.currentScreen == null) {
                for (var feature : FeatureManager.all()) {
                    int key = feature.keyCode();
                    if (key <= 0) continue;
                    boolean down = InputUtil.isKeyPressed(client.getWindow(), key);
                    if (down && heldBinds.add(key)) {
                        feature.toggle();
                        ConfigManager.save();
                    } else if (!down) heldBinds.remove(key);
                }
            } else {
                heldBinds.clear();
            }
        });
        PulseHud.register();
    }
}
