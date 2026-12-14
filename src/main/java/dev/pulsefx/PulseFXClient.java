
package dev.pulsefx;

import dev.pulsefx.config.ConfigManager;
import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.gui.PulseScreen;
import dev.pulsefx.hud.PulseHud;
import dev.pulsefx.render.VisualEffects;
import dev.pulsefx.render.RenderWindows;
import dev.pulsefx.render.PulseColors;
import dev.pulsefx.friends.FriendsManager;
import dev.pulsefx.mixin.AutoClickerInvoker;
import dev.pulsefx.optimization.ExtremeFpsManager;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Identifier;

import com.mojang.brigadier.arguments.StringArgumentType;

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

    // ЦВЕТА ЧАТА: создание текста с заданным цветом.
    private static Text colored(String text, int color) {
        return Text.literal(text).styled(style ->
                style.withColor(TextColor.fromRgb(color & 0xFFFFFF))
        );
    }

    // КОМАНДА INFO: вывод подсказки при отсутствии названия функции.
    private static void sendInfoUsage(
            net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source) {

        Text firstLine = Text.empty()
                .append(colored("PulseFX", PulseColors.accent()))
                .append(colored(" | ", 0x555555))
                .append(colored("Использование:", 0xAAAAAA));

        Text secondLine = colored(
                "/pulsefx info (название функции)",
                0xFFFFFF
        );

        source.sendFeedback(firstLine);
        source.sendFeedback(secondLine);
    }

    // КОМАНДА INFO: поиск функции и вывод её описания.
    private static void sendFeatureInfo(
            net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source,
            String name) {

        Feature feature = FeatureManager.all().stream()
                .filter(f -> f.name().equalsIgnoreCase(name.trim()))
                .findFirst()
                .orElse(null);

        if (feature == null) {
            source.sendFeedback(
                    colored("PulseFX | Функция не найдена: " + name, 0xFF5555)
            );
            return;
        }

        Text firstLine = Text.empty()
                .append(colored("PulseFX", PulseColors.accent()))
                .append(colored(" | ", 0x555555))
                .append(colored("Описание функции:", 0xAAAAAA));

        Text secondLine = Text.empty()
                .append(colored(feature.name(), PulseColors.accent()))
                .append(colored(" » ", 0xAAAAAA))
                .append(colored(feature.description(), 0xFFFFFF));

        source.sendFeedback(firstLine);
        source.sendFeedback(Text.empty());
        source.sendFeedback(secondLine);
    }

    @Override
    public void onInitializeClient() {

        FeatureManager.registerDefaults();
        ConfigManager.load();

        VisualEffects.register();
        RenderWindows.register();

        // КОМАНДЫ PULSEFX.
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->

                dispatcher.register(
                        ClientCommandManager.literal("pulsefx")

                                // КОМАНДА FRIEND: управление списком друзей.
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

                                // КОМАНДА INFO: информация о функциях PulseFX.
                                .then(ClientCommandManager.literal("info")

                                        // /pulsefx info
                                        .executes(ctx -> {
                                            sendInfoUsage(ctx.getSource());
                                            return 1;
                                        })

                                        // /pulsefx info Target ESP
                                        .then(ClientCommandManager.argument(
                                                "feature",
                                                StringArgumentType.greedyString()
                                        ).executes(ctx -> {
                                            String name = StringArgumentType.getString(ctx, "feature");
                                            sendFeatureInfo(ctx.getSource(), name);
                                            return 1;
                                        }))
                                )
                )
        );

        // КЛАВИША МЕНЮ: Right Shift.
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pulsefx.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            // ОТКРЫТИЕ И ЗАКРЫТИЕ МЕНЮ.
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new PulseScreen());
                } else if (client.currentScreen instanceof PulseScreen) {
                    client.setScreen(null);
                }
            }

            // KEYBINDS: обработка назначенных клавиш функций.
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

            // EXTREME FPS.
            ExtremeFpsManager.update(client);

            // ОБЩАЯ ПРОВЕРКА ВОЗМОЖНОСТИ ИСПОЛЬЗОВАНИЯ КЛИКЕРА.
            boolean canClick = client.player != null
                    && client.interactionManager != null
                    && client.currentScreen == null;

            // AUTO CLICKER.
            Feature autoClicker = FeatureManager.find("Auto Clicker")
                    .orElse(null);

            if (canClick
                    && autoClicker != null
                    && autoClicker.enabled()) {

                autoClickTicks++;

                int interval = Math.max(
                        1,
                        Math.min(100, autoClicker.intervalTicks())
                );

                if (autoClickTicks >= interval) {
                    autoClickTicks = 0;

                    ((AutoClickerInvoker) client).pulsefx$invokeDoAttack();
                }

            } else {
                autoClickTicks = 0;
            }
        });

        PulseHud.register();
    }
}
