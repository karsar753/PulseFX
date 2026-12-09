package dev.pulsefx;

import com.mojang.brigadier.arguments.StringArgumentType;
import dev.pulsefx.config.ConfigManager;
import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.friends.FriendsManager;
import dev.pulsefx.gui.PulseScreen;
import dev.pulsefx.hud.PulseHud;
import dev.pulsefx.render.VisualEffects;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

public final class PulseFXClient implements ClientModInitializer {
    public static final String MOD_ID = "pulsefx";

    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));

    private static KeyBinding menuKey;
    private static final Set<Integer> heldBinds = new HashSet<>();
    private static int tapeTicks;

    @Override
    public void onInitializeClient() {
        FeatureManager.registerDefaults();
        ConfigManager.load();
        VisualEffects.register();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(
                        ClientCommandManager.literal("pulsefx")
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
                                                })))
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
                                                })))
                                        .then(ClientCommandManager.literal("list")
                                                .executes(ctx -> {
                                                    ctx.getSource().sendFeedback(Text.literal(
                                                            "[PulseFX] Friends: "
                                                                    + String.join(", ", FriendsManager.all())
                                                    ));
                                                    return 1;
                                                }))
                                )
                )
        );

        menuKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.pulsefx.open_menu",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_RIGHT_SHIFT,
                        CATEGORY
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            handleTapeMouse(client);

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

                    if (key <= 0) {
                        continue;
                    }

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
        });

        PulseHud.register();
    }

    private static void handleTapeMouse(MinecraftClient client) {
        var tape = FeatureManager.find("Tape Mouse").orElse(null);

        if (tape == null
                || !tape.enabled()
                || client.player == null
                || client.world == null
                || client.currentScreen != null) {
            tapeTicks = 0;
            return;
        }

        if (++tapeTicks < tape.intervalTicks()) {
            return;
        }

        tapeTicks = 0;

        if (client.crosshairTarget instanceof EntityHitResult hit) {
            Entity target = hit.getEntity();

            if (target.isAlive()
                    && target != client.player
                    && client.interactionManager != null) {
                client.interactionManager.attackEntity(client.player, target);
                client.player.swingHand(Hand.MAIN_HAND);
            }
        }
    }
}
