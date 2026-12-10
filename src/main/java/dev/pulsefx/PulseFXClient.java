
package dev.pulsefx;

import dev.pulsefx.config.ConfigManager;
import dev.pulsefx.feature.ConfigManager;
import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.gui.PulseScreen;
import dev.pulsefx.hud.PulseHud;
import dev.pulsefx.render.VisualEffects;
import dev.pulsefx.render.RenderWindows;
import dev.pulsefx.friends.FriendsManager;
import dev.pulsefx.gps.GpsManager;
import dev.pulsefx.mixin.AutoClickerInvoker;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;

import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

public final class PulseFXClient implements ClientModInitializer {

    public static final String MOD_ID = "pulsefx";

    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));

    private static KeyBinding menuKey;

    private static final Set<Integer> heldBinds = new HashSet<>();

    private static int autoClickTicks = 0;

    @Override
    public void onInitializeClient() {

        FeatureManager.registerDefaults();
        ConfigManager.load();
        VisualEffects.register();
        RenderWindows.register();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->

                dispatcher.register(
                        ClientCommandManager.literal("pulsefx")

                                // FRIEND COMMANDS
                                .then(ClientCommandManager.literal("friend")

                                        .then(ClientCommandManager.literal("add")
                                                .then(ClientCommandManager.argument(
                                                        "name",
                                                        StringArgumentType.word()
                                                ).executes(ctx -> {
                                                    String name = StringArgumentType.getString(ctx, "name");
                                                    boolean added = FriendsManager.add(name);
                                                    ConfigManager.save();

                                                    ctx.getSource().sendFeedback(Text.literal(
                                                            added
                                                                    ? "[PulseFX] Friend added: " + name
                                                                    : "[PulseFX] Already in friend list."
                                                    ));

                                                    return 1;
                                                }))
                                        )

                                        .then(ClientCommandManager.literal("remove")
                                                .then(ClientCommandManager.argument(
                                                        "name",
                                                        StringArgumentType.word()
                                                ).executes(ctx -> {
                                                    String name = StringArgumentType.getString(ctx, "name");
                                                    boolean removed = FriendsManager.remove(name);
                                                    ConfigManager.save();

                                                    ctx.getSource().sendFeedback(Text.literal(
                                                            removed
                                                                    ? "[PulseFX] Friend removed: " + name
                                                                    : "[PulseFX] Friend not found."
                                                    ));

                                                    return 1;
                                                }))
                                        )

                                        .then(ClientCommandManager.literal("list")
                                                .executes(ctx -> {
                                                    ctx.getSource().sendFeedback(Text.literal(
                                                            "[PulseFX] Friends: " +
                                                                    String.join(", ", FriendsManager.all())
                                                    ));

                                                    return 1;
                                                }))
                                )

                                // GPS COMMANDS
                                .then(ClientCommandManager.literal("gps")

                                        .then(ClientCommandManager.literal("here")
                                                .executes(ctx -> {
                                                    GpsManager.setTargetHere();
                                                    ConfigManager.save();

                                                    ctx.getSource().sendFeedback(Text.literal(
                                                            "[PulseFX] GPS marker set at your position."
                                                    ));

                                                    return 1;
                                                })
                                        )

                                        .then(ClientCommandManager.literal("set")
                                                .then(ClientCommandManager.argument(
                                                        "x",
                                                        DoubleArgumentType.doubleArg()
                                                ).then(ClientCommandManager.argument(
                                                        "y",
                                                        DoubleArgumentType.doubleArg()
                                                ).then(ClientCommandManager.argument(
                                                        "z",
                                                        DoubleArgumentType.doubleArg()
                                                ).executes(ctx -> {
                                                    double x = DoubleArgumentType.getDouble(ctx, "x");
                                                    double y = DoubleArgumentType.getDouble(ctx, "y");
                                                    double z = DoubleArgumentType.getDouble(ctx, "z");

                                                    GpsManager.setTarget(x, y, z);
                                                    ConfigManager.save();

                                                    ctx.getSource().sendFeedback(Text.literal(
                                                            "[PulseFX] GPS marker set: "
                                                                    + x + " " + y + " " + z
                                                    ));

                                                    return 1;
                                                }))))
                                        )

                                        .then(ClientCommandManager.literal("clear")
                                                .executes(ctx -> {
                                                    GpsManager.clearTarget();
                                                    ConfigManager.save();

                                                    ctx.getSource().sendFeedback(Text.literal(
                                                            "[PulseFX] GPS marker cleared."
                                                    ));

                                                    return 1;
                                                })
                                        )
                                )
                )
        );

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pulsefx.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new PulseScreen());
                } else if (client.currentScreen instanceof PulseScreen) {
                    client.setScreen(null);
                }
            }

            if (client.getWindow() != null && client.currentScreen == null) {

                for (var feature : FeatureManager.all()) {

                    int key = feature.keyCode();

                    if (key <= 0) continue;

                    boolean down = InputUtil.isKeyPressed(client.getWindow(), key);

                    if (down && heldBinds.add(key)) {
                        feature.toggle();
                        ConfigManager.save();
                    } else if (!down) {
                        heldBinds.remove(key);
                    }
                }

            } else {
                heldBinds.clear();
            }

            // AUTO CLICKER
            Feature autoClicker = FeatureManager.find("Auto Clicker")
                    .orElse(null);

            if (autoClicker == null
                    || !autoClicker.enabled()
                    || client.player == null
                    || client.interactionManager == null
                    || client.currentScreen != null) {

                autoClickTicks = 0;
                return;
            }

            autoClickTicks++;

            int interval = Math.max(
                    1,
                    Math.min(100, autoClicker.intervalTicks())
            );

            if (autoClickTicks >= interval) {

                autoClickTicks = 0;

                ((AutoClickerInvoker) client).pulsefx$invokeDoAttack();
            }
        });

        PulseHud.register();
    }
}
