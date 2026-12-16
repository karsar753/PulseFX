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

    // ФУНКЦИЯ HUD: начальные координаты информационной панели.
    private static int hudX = 7, hudY = 7;

    // ФУНКЦИЯ HUD: состояния перетаскивания и изменения размера.
    private static boolean dragging;
    private static boolean resizing;

    // ФУНКЦИЯ HUD: масштаб информационной панели.
    private static float hudScale = 1.0f;

    // ФУНКЦИЯ HUD: смещение мыши относительно панели при перетаскивании.
    private static double dragOffsetX, dragOffsetY;

    // ФУНКЦИЯ HUD: состояние кнопки мыши на предыдущем тике.
    private static boolean mouseWasDown;

    // ФУНКЦИЯ HUD: запрет создания экземпляров класса.
    private PulseHud() {}

    // ФУНКЦИЯ HUD: получение координаты X панели.
    public static int x() {
        return hudX;
    }

    // ФУНКЦИЯ HUD: получение координаты Y панели.
    public static int y() {
        return hudY;
    }

    // ФУНКЦИЯ HUD: получение текущего масштаба панели.
    public static float scale() {
        return hudScale;
    }

    // ФУНКЦИЯ HUD: изменение масштаба с ограничением от 0.5 до 2.0.
    public static void setScale(float value) {
        hudScale = Math.max(0.5f, Math.min(2.0f, value));
    }

    // ФУНКЦИЯ HUD: установка координат панели.
    public static void setPosition(int x, int y) {
        hudX = Math.max(0, x);
        hudY = Math.max(0, y);
    }

    // ФУНКЦИЯ HUD: регистрация обработки мыши и отрисовки панели.
    public static void register() {

        // ФУНКЦИЯ HUD: обработка перемещения и изменения размера в чате.
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.getWindow() == null) return;

            // Редактирование HUD доступно при открытом чате.
            boolean editor = mc.currentScreen instanceof ChatScreen;

            if (!editor) {
                dragging = false;
                resizing = false;
                mouseWasDown = false;
                return;
            }

            // ФУНКЦИЯ HUD: перевод координат мыши в координаты интерфейса.
            double scaleX = mc.getWindow().getScaledWidth()
                    / (double) mc.getWindow().getWidth();

            double scaleY = mc.getWindow().getScaledHeight()
                    / (double) mc.getWindow().getHeight();

            double[] cx = new double[1], cy = new double[1];

            GLFW.glfwGetCursorPos(
                    mc.getWindow().getHandle(),
                    cx,
                    cy
            );

            double guiX = cx[0] * scaleX;
            double guiY = cy[0] * scaleY;

            // ФУНКЦИЯ HUD: проверка нажатия левой кнопки мыши.
            boolean down = GLFW.glfwGetMouseButton(
                    mc.getWindow().getHandle(),
                    GLFW.GLFW_MOUSE_BUTTON_1
            ) == GLFW.GLFW_PRESS;

            // ФУНКЦИЯ HUD: вычисление размеров панели с учётом масштаба.
            int width = Math.round(190 * hudScale);
            int height = Math.round(80 * hudScale);

            if (mc.player != null) {
                // ФУНКЦИЯ HUD: определение количества отображаемых строк.
                int lines = FeatureManager.find("HUD")
                        .map(f -> (f.showName() ? 1 : 0)
                                + (f.showPing() ? 1 : 0)
                                + (f.showFps() ? 1 : 0)
                                + (f.showMsk() ? 1 : 0)
                                + (f.showXyz() ? 1 : 0) + 1)
                        .orElse(1);

                height = Math.round((18 + lines * 12) * hudScale);
            }

            // ФУНКЦИЯ HUD: определение начала перетаскивания или изменения размера.
            if (down && !mouseWasDown
                    && guiX >= hudX && guiX <= hudX + width
                    && guiY >= hudY && guiY <= hudY + height) {

                resizing = guiX >= hudX + width - 16
                        && guiY >= hudY + height - 16;

                dragging = !resizing;

                dragOffsetX = guiX - hudX;
                dragOffsetY = guiY - hudY;
            }

            // ФУНКЦИЯ HUD: изменение масштаба при перетаскивании угла.
            if (down && resizing) {
                setScale((float) ((guiX - hudX) / 190.0));

            // ФУНКЦИЯ HUD: перемещение панели мышью.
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

            // ФУНКЦИЯ CONFIG: сохранение координат и масштаба после редактирования.
            if (!down && mouseWasDown && (dragging || resizing)) {
                dragging = false;
                resizing = false;
                dev.pulsefx.config.ConfigManager.save();
            }

            mouseWasDown = down;
        });
                    // ФУНКЦИЯ HUD И CUSTOM CROSSHAIR:
        // Регистрирует отрисовку элементов интерфейса.
        HudRenderCallback.EVENT.register((DrawContext ctx,
                net.minecraft.client.render.RenderTickCounter tickCounter) -> {

            MinecraftClient mc = MinecraftClient.getInstance();

            // ФУНКЦИЯ CUSTOM CROSSHAIR:
            // Отрисовывает прицел независимо от состояния HUD.
            Feature crosshair = FeatureManager.find("Custom Crosshair")
                    .orElse(null);

            if (crosshair != null && crosshair.enabled()
                    && mc.player != null) {
                drawCustomCrosshair(ctx, mc, crosshair);
            }

            // ФУНКЦИЯ HUD:
            // Получение настроек HUD из FeatureManager.
            Feature hud = FeatureManager.find("HUD").orElse(null);

            if (hud == null || !hud.enabled()) return;
            if (mc.player == null) return;

            // ФУНКЦИЯ HUD:
            // Получение пинга игрока.
            int ping = -1;

            if (mc.getNetworkHandler() != null) {
                var entry = mc.getNetworkHandler()
                        .getPlayerListEntry(mc.player.getUuid());

                if (entry != null) {
                    ping = entry.getLatency();
                }
            }

            // ФУНКЦИЯ HUD:
            // Формирование списка строк для отображения.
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

            // ФУНКЦИЯ HUD:
            // Дополнительная пустая строка.
            lines.add("");

            // ФУНКЦИЯ HUD:
            // Вычисление координат и размеров панели.
            int x = hudX;
            int y = hudY;
            int width = 190;
            int height = 18 + lines.size() * 12;

            // ФУНКЦИЯ HUD:
            // Применение масштаба при отрисовке.
            var matrices = ctx.getMatrices();

            matrices.pushMatrix();
            matrices.translate(x, y);
            matrices.scale(hudScale, hudScale);
            matrices.translate(-x, -y);

            // ФУНКЦИЯ HUD:
            // Отрисовка фоновой панели.
            PulseDraw.rounded(
                    ctx,
                    x,
                    y,
                    width,
                    height,
                    14,
                    0xD9101013
            );

            // ФУНКЦИЯ HUD:
            // Рамка вокруг панели в режиме редактирования.
            if (mc.currentScreen instanceof ChatScreen) {
                ctx.fill(
                        x - 2,
                        y - 2,
                        x + width + 2,
                        y + height + 2,
                        0x55FFFFFF
                );
            }

            // ФУНКЦИЯ CLIENT COLOR:
            // Получение акцентного цвета интерфейса.
            int accent = PulseColors.accent();

            // ФУНКЦИЯ HUD:
            // Цветная верхняя полоса панели.
            ctx.fill(x, y, x + width, y + 2, accent);

            // ФУНКЦИЯ HUD:
            // Отображение логотипа PFX.
            ctx.drawTextWithShadow(
                    mc.textRenderer,
                    Text.literal("PFX"),
                    x + 8,
                    y + 7,
                    accent
            );

            // ФУНКЦИЯ HUD:
            // Разделитель логотипа и названия клиента.
            ctx.drawTextWithShadow(
                    mc.textRenderer,
                    Text.literal("|"),
                    x + 34,
                    y + 7,
                    0xFFB7B7B7
            );

            // ФУНКЦИЯ HUD:
            // Отображение названия PulseFX.
            ctx.drawTextWithShadow(
                    mc.textRenderer,
                    Text.literal("PulseFX BETA"),
                    x + 43,
                    y + 7,
                    accent
            );

            // ФУНКЦИЯ HUD:
            // Маркер изменения размера в режиме редактирования.
            if (mc.currentScreen instanceof ChatScreen) {
                ctx.fill(
                        x + width - 7,
                        y + height - 7,
                        x + width,
                        y + height,
                        0xFFFFFFFF
                );
            }

            // ФУНКЦИЯ HUD:
            // Отрисовка информационных строк.
            int textY = y + 23;

            for (String line : lines) {
                if (!line.isEmpty()) {
                    ctx.drawTextWithShadow(
                            mc.textRenderer,
                            Text.literal(line),
                            x + 8,
                            textY,
                            0xFFE6E6E8
                    );
                }

                textY += 12;
            }

            // ФУНКЦИЯ HUD:
            // Завершение преобразований матрицы.
            matrices.popMatrix();
        });
    }

    // ФУНКЦИЯ CUSTOM CROSSHAIR:
    // Отрисовывает четыре линии прицела в центре экрана.
    private static void drawCustomCrosshair(
            DrawContext ctx,
            MinecraftClient mc,
            Feature crosshair
    ) {
        int centerX = mc.getWindow().getScaledWidth() / 2;
        int centerY = mc.getWindow().getScaledHeight() / 2;

        // ФУНКЦИЯ CUSTOM CROSSHAIR:
        // Размер и толщина берутся из настроек функции.
        int length = Math.max(2,
                Math.min(20, (int) Math.round(crosshair.size() * 4.0)));

        int thickness = Math.max(1,
                Math.min(5, (int) Math.round(crosshair.thickness())));

        // ФУНКЦИЯ CUSTOM CROSSHAIR:
        // Расстояние между центром и линиями прицела.
        int gap = Math.max(2, length / 3);

        // ФУНКЦИЯ CLIENT COLOR:
        // Использует цвет выбранной темы PulseFX.
        int color = PulseColors.accent();

        // ФУНКЦИЯ CUSTOM CROSSHAIR:
        // Левая линия.
        ctx.fill(
                centerX - gap - length,
                centerY - thickness / 2,
                centerX - gap,
                centerY - thickness / 2 + thickness,
                color
        );

        // ФУНКЦИЯ CUSTOM CROSSHAIR:
        // Правая линия.
        ctx.fill(
                centerX + gap,
                centerY - thickness / 2,
                centerX + gap + length,
                centerY - thickness / 2 + thickness,
                color
        );

        // ФУНКЦИЯ CUSTOM CROSSHAIR:
        // Верхняя линия.
        ctx.fill(
                centerX - thickness / 2,
                centerY - gap - length,
                centerX - thickness / 2 + thickness,
                centerY - gap,
                color
        );

        // ФУНКЦИЯ CUSTOM CROSSHAIR:
        // Нижняя линия.
        ctx.fill(
                centerX - thickness / 2,
                centerY + gap,
                centerX - thickness / 2 + thickness,
                centerY + gap + length,
                color
        );
    }
}
