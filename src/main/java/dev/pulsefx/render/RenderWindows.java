
package dev.pulsefx.render;

import dev.pulsefx.config.ConfigManager;
import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.entity.effect.StatusEffectCategory;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** Draggable information panels. Panels can be repositioned while chat is open. */
public final class RenderWindows {
    private static final Panel TARGET = new Panel(215, 12, 150, 54);
    private static final Panel COOLDOWN = new Panel(215, 78, 170, 72);
    private static final Panel POTIONS = new Panel(215, 162, 190, 100);

    private static boolean mouseDown;
    private static Panel dragging;
    private static double offsetX, offsetY;

    private RenderWindows() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(RenderWindows::tick);
        HudRenderCallback.EVENT.register((ctx, tickCounter) -> render(ctx));
    }

    private static void tick(MinecraftClient mc) {
        if (mc.getWindow() == null || !(mc.currentScreen instanceof ChatScreen)) {
            dragging = null;
            mouseDown = false;
            return;
        }

        double sx = mc.getWindow().getScaledWidth()
                / (double) mc.getWindow().getWidth();
        double sy = mc.getWindow().getScaledHeight()
                / (double) mc.getWindow().getHeight();

        double[] mx = new double[1];
        double[] my = new double[1];

        GLFW.glfwGetCursorPos(mc.getWindow().getHandle(), mx, my);

        double x = mx[0] * sx;
        double y = my[0] * sy;

        boolean down = GLFW.glfwGetMouseButton(
                mc.getWindow().getHandle(),
                GLFW.GLFW_MOUSE_BUTTON_1
        ) == GLFW.GLFW_PRESS;

        if (down && !mouseDown) {
            Panel[] panels = {POTIONS, COOLDOWN, TARGET};

            for (Panel panel : panels) {
                if (enabled(panel)
                        && x >= panel.x
                        && x <= panel.x + panel.w
                        && y >= panel.y
                        && y <= panel.y + panel.h) {

                    dragging = panel;
                    offsetX = x - panel.x;
                    offsetY = y - panel.y;
                    break;
                }
            }
        }

        if (down && dragging != null) {
            dragging.x = clamp(
                    (int) (x - offsetX),
                    0,
                    mc.getWindow().getScaledWidth() - dragging.w
            );

            dragging.y = clamp(
                    (int) (y - offsetY),
                    0,
                    mc.getWindow().getScaledHeight() - dragging.h
            );
        }

        if (!down && mouseDown && dragging != null) {
            dragging = null;
            ConfigManager.save();
        }

        mouseDown = down;
    }

    public static int[] position(String id) {
        Panel p = panel(id);
        return new int[]{p.x, p.y};
    }

    public static void setPosition(String id, int x, int y) {
        Panel p = panel(id);
        p.x = Math.max(0, x);
        p.y = Math.max(0, y);
    }

    private static Panel panel(String id) {
        return switch (id) {
            case "targetInfo" -> TARGET;
            case "itemCooldown" -> COOLDOWN;
            case "potionsList" -> POTIONS;
            default -> throw new IllegalArgumentException(
                    "Unknown panel: " + id
            );
        };
    }

    private static boolean enabled(Panel p) {
        String name = p == TARGET
                ? "Target Info"
                : p == COOLDOWN
                ? "Item Cooldown"
                : "Potions List";

        return FeatureManager.find(name)
                .map(Feature::enabled)
                .orElse(false);
    }

    private static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player == null || mc.world == null) {
            return;
        }

        if (enabled(TARGET)) {
            renderTarget(ctx, mc);
        }

        if (enabled(COOLDOWN)) {
            renderCooldown(ctx, mc);
        }

        if (enabled(POTIONS)) {
            renderPotions(ctx, mc);
        }
    }

    private static void renderTarget(
            DrawContext ctx,
            MinecraftClient mc
    ) {
        String name = "Нет цели";
        String hp = "HP: —";

        if (mc.crosshairTarget
                instanceof net.minecraft.util.hit.EntityHitResult hit
                && hit.getEntity() instanceof PlayerEntity player
                && player.isAlive()) {

            name = player.getName().getString();

            hp = String.format(
                    java.util.Locale.ROOT,
                    "HP: %.1f / %.1f",
                    player.getHealth(),
                    player.getMaxHealth()
            );
        }

        panel(
                ctx,
                mc,
                TARGET,
                "Target Info",
                List.of(name, hp)
        );
    }

    private static void renderCooldown(
            DrawContext ctx,
            MinecraftClient mc
    ) {
        List<String> lines = new ArrayList<>();

        ItemStack main = mc.player.getMainHandStack();
        ItemStack off = mc.player.getOffHandStack();

        addCooldownLine(lines, mc, main, "Main hand");

        if (!off.isEmpty()) {
            addCooldownLine(lines, mc, off, "Off hand");
        }

        float attack = mc.player.getAttackCooldownProgress(0.0f);

        lines.add("Attack: " + Math.round(attack * 100) + "%");

        panel(
                ctx,
                mc,
                COOLDOWN,
                "Item Cooldown",
                lines
        );
    }

    private static void addCooldownLine(
            List<String> lines,
            MinecraftClient mc,
            ItemStack stack,
            String label
    ) {
        if (stack.isEmpty()) {
            return;
        }

        float progress = mc.player.getItemCooldownManager()
                .getCooldownProgress(stack, 0.0f);

        lines.add(
                label + ": "
                        + stack.getName().getString()
                        + " "
                        + Math.round((1.0f - progress) * 100)
                        + "%"
        );
    }

    // Исправленный порядок аргументов:
    // сначала DrawContext, затем MinecraftClient.
    private static void renderPotions(
            DrawContext ctx,
            MinecraftClient mc
    ) {
        List<String> lines = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();

        for (var effect : mc.player.getStatusEffects()) {
            var type = effect.getEffectType().value();

            boolean positive = type.getCategory()
                    == StatusEffectCategory.BENEFICIAL;

            colors.add(
                    positive ? 0xFF9BFF45 : 0xFFFF5555
            );

            int totalSeconds = Math.max(
                    0,
                    effect.getDuration() / 20
            );

            String duration = effect.isInfinite()
                    ? "∞"
                    : String.format(
                            java.util.Locale.ROOT,
                            "%d:%02d",
                            totalSeconds / 60,
                            totalSeconds % 60
                    );

            lines.add(
                    type.getName().getString()
                            + ": "
                            + duration
            );
        }

        panel(
                ctx,
                mc,
                POTIONS,
                "Potions List",
                lines
        );

        if (!lines.isEmpty()) {
            int y = POTIONS.y + 23;

            for (int i = 0; i < lines.size() && i < 10; i++) {
                ctx.drawTextWithShadow(
                        mc.textRenderer,
                        Text.literal(lines.get(i)),
                        POTIONS.x + 8,
                        y,
                        colors.get(i)
                );

                y += 11;
            }
        }
    }

    private static void panel(
            DrawContext ctx,
            MinecraftClient mc,
            Panel p,
            String title,
            List<String> lines
    ) {
        int height = Math.max(
                p.h,
                23 + Math.min(lines.size(), 10) * 11 + 5
        );

        ctx.fill(
                p.x,
                p.y,
                p.x + p.w,
                p.y + height,
                0xD9101015
        );

        int accent = PulseColors.accent();

        ctx.fill(
                p.x,
                p.y,
                p.x + p.w,
                p.y + 2,
                accent
        );

        ctx.fill(
                p.x,
                p.y + 2,
                p.x + 2,
                p.y + height,
                accent
        );

        ctx.drawTextWithShadow(
                mc.textRenderer,
                Text.literal(title),
                p.x + 8,
                p.y + 7,
                accent
        );

        if (p != POTIONS) {
            int y = p.y + 23;

            for (String line : lines) {
                ctx.drawTextWithShadow(
                        mc.textRenderer,
                        Text.literal(line),
                        p.x + 8,
                        y,
                        0xFFE7E7EA
                );

                y += 12;
            }
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(
                min,
                max < min ? min : Math.min(max, value)
        );
    }

    private static final class Panel {
        int x;
        int y;

        final int w;
        final int h;

        Panel(int x, int y, int w, int h) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
        }
    }
}
