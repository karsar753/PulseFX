package dev.pulsefx.hud;

import dev.pulsefx.config.ConfigManager;
import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.render.PulseColors;
import dev.pulsefx.render.VisualEffects;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.entity.effect.StatusEffectInstance;
import org.lwjgl.glfw.GLFW;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

public final class PulseHud {
    private static int hudX = 7, hudY = 7;
    private static int targetX = 220, targetY = 30;
    private static int effectsX = 220, effectsY = 100;
    private static int cooldownX = 220, cooldownY = 230;
    private static DragWindow dragging = DragWindow.NONE;
    private static double dragOffsetX, dragOffsetY;
    private static boolean mouseWasDown;

    private PulseHud() {}

    public static int x() { return hudX; }
    public static int y() { return hudY; }
    public static int targetX() { return targetX; }
    public static int targetY() { return targetY; }
    public static int effectsX() { return effectsX; }
    public static int effectsY() { return effectsY; }
    public static int cooldownX() { return cooldownX; }
    public static int cooldownY() { return cooldownY; }

    public static void setPosition(int x, int y) {
        hudX = Math.max(0, x);
        hudY = Math.max(0, y);
    }

    public static void setTargetPosition(int x, int y) {
        targetX = Math.max(0, x);
        targetY = Math.max(0, y);
    }

    public static void setEffectsPosition(int x, int y) {
        effectsX = Math.max(0, x);
        effectsY = Math.max(0, y);
    }

    public static void setCooldownPosition(int x, int y) {
        cooldownX = Math.max(0, x);
        cooldownY = Math.max(0, y);
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(PulseHud::handleDragging);
        HudRenderCallback.EVENT.register(
                (ctx, tickCounter) -> render(ctx, tickCounter)
        );
    }

    private static void handleDragging(MinecraftClient mc) {
        if (mc.getWindow() == null) return;

        if (!(mc.currentScreen instanceof ChatScreen)) {
            dragging = DragWindow.NONE;
            mouseWasDown = false;
            return;
        }

        double sx = mc.getWindow().getScaledWidth()
                / (double) mc.getWindow().getWidth();
        double sy = mc.getWindow().getScaledHeight()
                / (double) mc.getWindow().getHeight();

        double[] cx = {0}, cy = {0};
        GLFW.glfwGetCursorPos(mc.getWindow().getHandle(), cx, cy);

        double mx = cx[0] * sx;
        double my = cy[0] * sy;

        boolean down = GLFW.glfwGetMouseButton(
                mc.getWindow().getHandle(),
                GLFW.GLFW_MOUSE_BUTTON_1
        ) == GLFW.GLFW_PRESS;

        if (down && !mouseWasDown) {
            if (inside(mx, my, hudX, hudY, 190, hudHeight(mc))) {
                startDrag(DragWindow.HUD, mx, my, hudX, hudY);
            } else if (showTarget(mc)
                    && inside(mx, my, targetX, targetY, 174, 52)) {
                startDrag(DragWindow.TARGET, mx, my, targetX, targetY);
            } else if (showEffects(mc)
                    && inside(mx, my, effectsX, effectsY, 190, effectsHeight(mc))) {
                startDrag(DragWindow.EFFECTS, mx, my, effectsX, effectsY);
            } else if (showCooldown(mc)
                    && inside(mx, my, cooldownX, cooldownY, 190, cooldownHeight(mc))) {
                startDrag(DragWindow.COOLDOWN, mx, my, cooldownX, cooldownY);
            }
        }

        if (down && dragging != DragWindow.NONE) {
            int nx = (int) (mx - dragOffsetX);
            int ny = (int) (my - dragOffsetY);

            switch (dragging) {
                case HUD -> {
                    hudX = clampX(mc, nx, 190);
                    hudY = clampY(mc, ny, hudHeight(mc));
                }
                case TARGET -> {
                    targetX = clampX(mc, nx, 174);
                    targetY = clampY(mc, ny, 52);
                }
                case EFFECTS -> {
                    effectsX = clampX(mc, nx, 190);
                    effectsY = clampY(mc, ny, effectsHeight(mc));
                }
                case COOLDOWN -> {
                    cooldownX = clampX(mc, nx, 190);
                    cooldownY = clampY(mc, ny, cooldownHeight(mc));
                }
                default -> {}
            }
        }

        if (!down && mouseWasDown && dragging != DragWindow.NONE) {
            dragging = DragWindow.NONE;
            ConfigManager.save();
        }

        mouseWasDown = down;
    }

    private static void startDrag(
            DragWindow window,
            double mx,
            double my,
            int x,
            int y
    ) {
        dragging = window;
        dragOffsetX = mx - x;
        dragOffsetY = my - y;
    }

    private static boolean inside(
            double mx, double my,
            int x, int y,
            int w, int h
    ) {
        return mx >= x && mx <= x + w
                && my >= y && my <= y + h;
    }

    private static int clampX(MinecraftClient mc, int x, int w) {
        return Math.max(0, Math.min(
                mc.getWindow().getScaledWidth() - w, x
        ));
    }

    private static int clampY(MinecraftClient mc, int y, int h) {
        return Math.max(0, Math.min(
                mc.getWindow().getScaledHeight() - h, y
        ));
    }

    private static void render(
            DrawContext ctx,
            net.minecraft.client.render.RenderTickCounter tickCounter
    ) {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player == null) return;

        Feature hud = FeatureManager.find("HUD").orElse(null);

        if (hud != null && hud.enabled()) {
            drawMainHud(ctx, mc, hud);
        }

        if (showTarget(mc)) drawTarget(ctx, mc);
        if (showEffects(mc)) drawEffects(ctx, mc);
        if (showCooldown(mc)) drawCooldown(ctx, mc, 1.0f);
    }

    private static void drawMainHud(
            DrawContext ctx,
            MinecraftClient mc,
            Feature hud
    ) {
        int ping = -1;

        if (mc.getNetworkHandler() != null) {
            var entry = mc.getNetworkHandler()
                    .getPlayerListEntry(mc.player.getUuid());

            if (entry != null) ping = entry.getLatency();
        }

        List<String[]> rows = new ArrayList<>();

        if (hud.showName()) {
            rows.add(new String[]{"Ник:", mc.player.getName().getString()});
        }

        if (hud.showPing()) {
            rows.add(new String[]{"Пинг:", ping < 0 ? "—" : ping + " ms"});
        }

        if (hud.showFps()) {
            rows.add(new String[]{"FPS:", String.valueOf(mc.getCurrentFps())});
        }

        if (hud.showTarget()) {
            rows.add(new String[]{
                    "Таргет:",
                    VisualEffects.activeTarget().isBlank()
                            ? "—" : VisualEffects.activeTarget()
            });
        }

        if (hud.showMskTime()) {
            rows.add(new String[]{
                    "МСК:",
                    ZonedDateTime.now(ZoneId.of("Europe/Moscow"))
                            .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"))
            });
        }

        int x = hudX, y = hudY, w = 190;
        int h = 34 + rows.size() * 13;

        boolean right = x + 95 > mc.getWindow().getScaledWidth() / 2;

        ctx.fill(x, y, x + w, y + h, 0xD9101013);

        int accent = PulseColors.accent();
        int secondary = PulseColors.secondary();

        if (right) {
            ctx.fill(x + w - 2, y, x + w, y + h, accent);
            ctx.fill(x, y, x + w / 2, y + 2, secondary);
            ctx.fill(x + w / 2, y, x + w, y + 2, PulseColors.tertiary());
        } else {
            ctx.fill(x, y, x + 2, y + h, accent);
            ctx.fill(x, y, x + w / 2, y + 2, secondary);
            ctx.fill(x + w / 2, y, x + w, y + 2, PulseColors.tertiary());
        }

        String title = "PulseFX BETA";
        int titleX = right
                ? x + w - 8 - mc.textRenderer.getWidth(title)
                : x + 8;

        ctx.drawTextWithShadow(
                mc.textRenderer,
                Text.literal(title),
                titleX, y + 7, accent
        );

        int yy = y + 23;

        for (String[] row : rows) {
            int labelWidth = mc.textRenderer.getWidth(row[0]);
            int valueWidth = mc.textRenderer.getWidth(row[1]);

            if (right) {
                int end = x + w - 8;

                ctx.drawTextWithShadow(
                        mc.textRenderer,
                        Text.literal(row[0]),
                        end - labelWidth - valueWidth - 5,
                        yy, 0xFFBDBDC4
                );

                ctx.drawTextWithShadow(
                        mc.textRenderer,
                        Text.literal(row[1]),
                        end - valueWidth,
                        yy, 0xFFD8D8DC
                );
            } else {
                ctx.drawTextWithShadow(
                        mc.textRenderer,
                        Text.literal(row[0]),
                        x + 8, yy, 0xFFBDBDC4
                );

                ctx.drawTextWithShadow(
                        mc.textRenderer,
                        Text.literal(row[1]),
                        x + 8 + labelWidth + 5,
                        yy, 0xFFD8D8DC
                );
            }

            yy += 13;
        }

        if (mc.currentScreen instanceof ChatScreen) {
            outline(ctx, x, y, w, h, 0x66FFFFFF);
        }
    }

    private static boolean showTarget(MinecraftClient mc) {
        return mc.player != null
                && FeatureManager.find("HUD")
                .map(Feature::showTarget).orElse(false)
                && FeatureManager.find("Target ESP")
                .map(Feature::enabled).orElse(false)
                && VisualEffects.targetEntity() != null;
    }

    private static void drawTarget(DrawContext ctx, MinecraftClient mc) {
        Entity target = VisualEffects.targetEntity();

        if (target == null) return;

        int x = targetX, y = targetY;

        ctx.fill(x, y, x + 174, y + 52, 0xE0121218);
        outline(ctx, x, y, 174, 52, PulseColors.accent());
        ctx.fill(x, y, x + 174, y + 2, PulseColors.accent());

        ctx.drawTextWithShadow(
                mc.textRenderer,
                Text.literal("TARGET INFO"),
                x + 8, y + 7, PulseColors.accent()
        );

        ctx.drawTextWithShadow(
                mc.textRenderer,
                target.getName(),
                x + 8, y + 22, 0xFFE5E5E8
        );

        if (target instanceof LivingEntity living) {
            float max = Math.max(1, living.getMaxHealth());
            float health = Math.max(0, living.getHealth());

            int barW = (int) (154 * Math.min(1, health / max));

            ctx.fill(x + 8, y + 39, x + 166, y + 45, 0xFF45454E);
            ctx.fill(x + 8, y + 39, x + 8 + barW, y + 45, 0xFF59C66D);

            String hp = String.format(
                    java.util.Locale.ROOT,
                    "%.1f / %.1f HP",
                    health, max
            );

            ctx.drawTextWithShadow(
                    mc.textRenderer,
                    Text.literal(hp),
                    x + 8, y + 29, 0xFFD8D8DC
            );
        }

        if (mc.currentScreen instanceof ChatScreen) {
            outline(ctx, x - 1, y - 1, 176, 54, 0x99FFFFFF);
        }
    }

    private static boolean showEffects(MinecraftClient mc) {
        return mc.player != null
                && !mc.player.getStatusEffects().isEmpty();
    }

    private static int effectsHeight(MinecraftClient mc) {
        return 25 + mc.player.getStatusEffects().size() * 14;
    }

    private static void drawEffects(DrawContext ctx, MinecraftClient mc) {
        int x = effectsX, y = effectsY, w = 190;
        int h = effectsHeight(mc);

        ctx.fill(x, y, x + w, y + h, 0xE0121218);
        outline(ctx, x, y, w, h, PulseColors.accent());
        ctx.fill(x, y, x + w, y + 2, PulseColors.accent());

        ctx.drawTextWithShadow(
                mc.textRenderer,
                Text.literal("PLAYER EFFECTS"),
                x + 8, y + 7, PulseColors.accent()
        );

        int yy = y + 22;

        for (StatusEffectInstance effect : mc.player.getStatusEffects()) {
            boolean positive = effect.getEffectType().value().isBeneficial();
            int color = positive ? 0xFF63D47A : 0xFFE45B5B;

            String name = effect.getEffectType().value()
                    .getName().getString();

            int sec = Math.max(0, effect.getDuration() / 20);

            String duration = effect.isInfinite()
                    ? "∞"
                    : String.format(
                            java.util.Locale.ROOT,
                            "%d:%02d",
                            sec / 60, sec % 60
                    );

            ctx.drawTextWithShadow(
                    mc.textRenderer,
                    Text.literal(name),
                    x + 8, yy, color
            );

            int dw = mc.textRenderer.getWidth(duration);

            ctx.drawTextWithShadow(
                    mc.textRenderer,
                    Text.literal(duration),
                    x + w - 8 - dw, yy, 0xFFD8D8DC
            );

            yy += 14;
        }

        if (mc.currentScreen instanceof ChatScreen) {
            outline(ctx, x - 1, y - 1, w + 2, h + 2, 0x99FFFFFF);
        }
    }

    private static boolean showCooldown(MinecraftClient mc) {
        return mc.player != null
                && FeatureManager.find("Item Cooldown")
                .map(Feature::enabled).orElse(false);
    }

    private static int cooldownHeight(MinecraftClient mc) {
        return 28 + cooldownStacks(mc).size() * 15;
    }

    private static List<ItemStack> cooldownStacks(MinecraftClient mc) {
        List<ItemStack> list = new ArrayList<>();
        java.util.Set<net.minecraft.item.Item> seen = new java.util.HashSet<>();

        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);

            if (!stack.isEmpty()
                    && seen.add(stack.getItem())
                    && mc.player.getItemCooldownManager().isCoolingDown(stack)) {
                list.add(stack);
            }
        }

        ItemStack off = mc.player.getOffHandStack();

        if (!off.isEmpty()
                && seen.add(off.getItem())
                && mc.player.getItemCooldownManager().isCoolingDown(off)) {
            list.add(off);
        }

        return list;
    }

    private static void drawCooldown(
            DrawContext ctx,
            MinecraftClient mc,
            float tickDelta
    ) {
        List<ItemStack> stacks = cooldownStacks(mc);

        int x = cooldownX, y = cooldownY, w = 190;
        int h = cooldownHeight(mc);

        ctx.fill(x, y, x + w, y + h, 0xE0121218);
        outline(ctx, x, y, w, h, PulseColors.accent());
        ctx.fill(x, y, x + w, y + 2, PulseColors.accent());

        ctx.drawTextWithShadow(
                mc.textRenderer,
                Text.literal("ITEM COOLDOWN"),
                x + 8, y + 7, PulseColors.accent()
        );

        int yy = y + 22;

        for (ItemStack stack : stacks) {
            float progress = mc.player.getItemCooldownManager()
                    .getCooldownProgress(stack, tickDelta);

            int remain = (int) Math.ceil(progress * 100);

            String label = stack.getName().getString();

            if (label.length() > 17) {
                label = label.substring(0, 17);
            }

            ctx.drawTextWithShadow(
                    mc.textRenderer,
                    Text.literal(label),
                    x + 8, yy, 0xFFE2E2E5
            );

            ctx.drawTextWithShadow(
                    mc.textRenderer,
                    Text.literal("" + remain + "%"),
                    x + 158, yy, 0xFFD8D8DC
            );

            ctx.fill(x + 8, yy + 10, x + 174, yy + 13, 0xFF45454E);
            ctx.fill(
                    x + 8, yy + 10,
                    x + 8 + (int) (166 * progress),
                    yy + 13,
                    PulseColors.accent()
            );

            yy += 15;
        }

        if (stacks.isEmpty()) {
            ctx.drawTextWithShadow(
                    mc.textRenderer,
                    Text.literal("Нет активных перезарядок"),
                    x + 8, yy, 0xFFAAAAAA
            );
        }

        if (mc.currentScreen instanceof ChatScreen) {
            outline(ctx, x - 1, y - 1, w + 2, h + 2, 0x99FFFFFF);
        }
    }

    private static int hudHeight(MinecraftClient mc) {
        Feature f = FeatureManager.find("HUD").orElse(null);

        int count = f == null ? 1
                : (f.showName() ? 1 : 0)
                + (f.showPing() ? 1 : 0)
                + (f.showFps() ? 1 : 0)
                + (f.showTarget() ? 1 : 0)
                + (f.showMskTime() ? 1 : 0);

        return 34 + count * 13;
    }

    private static void outline(
            DrawContext ctx,
            int x, int y,
            int w, int h,
            int color
    ) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y, x + 1, y + h, color);
        ctx.fill(x + w - 1, y, x + w, y + h, color);
    }

    private enum DragWindow {
        NONE, HUD, TARGET, EFFECTS, COOLDOWN
    }
}
