package dev.pulsefx.hud;

import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.render.PulseColors;
import dev.pulsefx.render.PulseDraw;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.screen.ChatScreen;
import org.lwjgl.glfw.GLFW;

public final class PulseHud {
    private static int hudX = 7, hudY = 7;
    private static boolean dragging;
    private static boolean resizing;
    private static float hudScale = 1.0f;
    private static double dragOffsetX, dragOffsetY;
    private static boolean mouseWasDown;

    private PulseHud() {}

    public static int x() {
        return hudX;
    }

    public static int y() {
        return hudY;
    }

    public static float scale() {
        return hudScale;
    }

    public static void setScale(float value) {
        hudScale = Math.max(0.5f, Math.min(2.0f, value));
    }

    public static void setPosition(int x, int y) {
        hudX = Math.max(0, x);
        hudY = Math.max(0, y);
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.getWindow() == null) return;

            boolean editor = mc.currentScreen instanceof ChatScreen;
            if (!editor) {
                dragging = false;
                resizing = false;
                mouseWasDown = false;
                return;
            }

            double scaleX = mc.getWindow().getScaledWidth()
                    / (double) mc.getWindow().getWidth();
            double scaleY = mc.getWindow().getScaledHeight()
                    / (double) mc.getWindow().getHeight();

            double[] cx = new double[1], cy = new double[1];
            GLFW.glfwGetCursorPos(mc.getWindow().getHandle(), cx, cy);

            double guiX = cx[0] * scaleX;
            double guiY = cy[0] * scaleY;

            boolean down = GLFW.glfwGetMouseButton(
                    mc.getWindow().getHandle(),
                    GLFW.GLFW_MOUSE_BUTTON_1
            ) == GLFW.GLFW_PRESS;

            int width = Math.round(190 * hudScale);
            int height = Math.round(80 * hudScale);

            if (mc.player != null) {
                int lines = FeatureManager.find("HUD")
                        .map(f -> (f.showName() ? 1 : 0)
                                + (f.showPing() ? 1 : 0)
                                + (f.showFps() ? 1 : 0)
                                + (f.showMsk() ? 1 : 0)
                                + (f.showXyz() ? 1 : 0) + 1)
                        .orElse(1);

                height = Math.round((18 + lines * 12) * hudScale);
            }

            if (down && !mouseWasDown
                    && guiX >= hudX && guiX <= hudX + width
                    && guiY >= hudY && guiY <= hudY + height) {
                resizing = guiX >= hudX + width - 16
                        && guiY >= hudY + height - 16;
                dragging = !resizing;
                dragOffsetX = guiX - hudX;
                dragOffsetY = guiY - hudY;
            }

            if (down && resizing) {
                setScale((float) ((guiX - hudX) / 190.0));
            } else if (down && dragging) {
                hudX = Math.max(0, Math.min(
                        mc.getWindow().getScaledWidth() - width,
                        (int) (guiX - dragOffsetX)
                ));

                hudY = Math.max(0, Math.min(
                        mc.getWindow().getScaledHeight() - height,
                        (int) (guiY - dragOffsetY)
                ));
            }

            if (!down && mouseWasDown && (dragging || resizing)) {
                dragging = false;
                resizing = false;
                dev.pulsefx.config.ConfigManager.save();
            }

            mouseWasDown = down;
        });

        HudRenderCallback.EVENT.register((DrawContext ctx,
                net.minecraft.client.render.RenderTickCounter tickCounter) -> {

            Feature hud = FeatureManager.find("HUD").orElse(null);
            if (hud == null || !hud.enabled()) return;

            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null) return;

            int ping = -1;

            if (mc.getNetworkHandler() != null) {
                var entry = mc.getNetworkHandler()
                        .getPlayerListEntry(mc.player.getUuid());

                if (entry != null) {
                    ping = entry.getLatency();
                }
            }

            java.util.List<String> lines = new java.util.ArrayList<>();

            if (hud.showName()) {
                lines.add("Ник: " + mc.player.getName().getString());
            }

            if (hud.showPing()) {
                lines.add("Пинг: " + (ping < 0 ? "—" : ping + " ms"));
            }

            if (hud.showFps()) {
                lines.add("FPS: " + mc.getCurrentFps());
            }

            if (hud.showMsk()) {
                String moscowTime = java.time.ZonedDateTime.now(
                        java.time.ZoneId.of("Europe/Moscow")
                ).format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));

                lines.add("MSK: " + moscowTime);
            }

            if (hud.showXyz()) {
                var pos = mc.player.getBlockPos();

                lines.add("XYZ: " + pos.getX() + " "
                        + pos.getY() + " " + pos.getZ());
            }

            // Пустая строка в HUD
            lines.add("");

            int x = hudX;
            int y = hudY;
            int width = 190;
            int height = 18 + lines.size() * 12;

            var matrices = ctx.getMatrices();
            matrices.pushMatrix();
            matrices.translate(x, y);
            matrices.scale(hudScale, hudScale);
            matrices.translate(-x, -y);

            PulseDraw.rounded(ctx, x, y, width, height, 14, 0xD9101013);

            if (mc.currentScreen instanceof ChatScreen) {
                ctx.fill(x - 2, y - 2, x + width + 2,
                        y + height + 2, 0x55FFFFFF);
            }

            int accent = PulseColors.accent();

            ctx.fill(x, y, x + width, y + 2, accent);

            ctx.drawTextWithShadow(
                    mc.textRenderer,
                    Text.literal("PFX"),
                    x + 8, y + 7, accent
            );

            ctx.drawTextWithShadow(
                    mc.textRenderer,
                    Text.literal("|"),
                    x + 34, y + 7, 0xFFB7B7B7
            );

            ctx.drawTextWithShadow(
                    mc.textRenderer,
                    Text.literal("PulseFX BETA"),
                    x + 43, y + 7, accent
            );

            if (mc.currentScreen instanceof ChatScreen) {
                ctx.fill(x + width - 7, y + height - 7,
                        x + width, y + height, 0xFFFFFFFF);
            }

            int textY = y + 23;

            for (String line : lines) {
                if (!line.isEmpty()) {
                    ctx.drawTextWithShadow(
                            mc.textRenderer,
                            Text.literal(line),
                            x + 8, textY, 0xFFE6E6E8
                    );
                }

                textY += 12;
            }

            matrices.popMatrix();
        });
    }
}
