package dev.pulsefx.gui;

import net.minecraft.client.input.CharInput;
import dev.pulsefx.config.ConfigManager;
import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.render.PulseColors;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class PulseScreen extends Screen {

    private static final String[] CATEGORIES = {
            "VISUALS",
            "HUD",
            "RENDER"
    };

    private static final int WW = 780;
    private static final int WH = 420;
    private static final float UI_SCALE = 0.60f;

    private String activeCategory = "VISUALS";
    private Feature selected;
    private boolean waitingForBind;
    private int scroll;

    public PulseScreen() {
        super(Text.literal("PulseFX"));
    }

    private double logicalX(double value) {
        return width / 2.0 + (value - width / 2.0) / UI_SCALE;
    }

    private double logicalY(double value) {
        return height / 2.0 + (value - height / 2.0) / UI_SCALE;
    }

    private int left() {
        return width / 2 - WW / 2;
    }

    private int top() {
        return height / 2 - WH / 2;
    }

    private int accent() {
        return PulseColors.accent();
    }

    private List<Feature> visible() {
        List<Feature> list = new ArrayList<>();

        for (Feature f : FeatureManager.all()) {
            if (f.category().equalsIgnoreCase(activeCategory)) {
                list.add(f);
            }
        }

        return list;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        var matrices = ctx.getMatrices();

        matrices.pushMatrix();
        matrices.translate(width / 2.0f, height / 2.0f);
        matrices.scale(UI_SCALE, UI_SCALE);
        matrices.translate(-width / 2.0f, -height / 2.0f);

        int x = left();
        int y = top();
        int a = accent();

        ctx.fill(0, 0, width, height, 0x99000000);
        ctx.fill(x, y, x + WW, y + WH, 0xF0141419);

        ctx.fill(x, y, x + WW / 3, y + 3, a);
        ctx.fill(
                x + WW / 3,
                y,
                x + WW * 2 / 3,
                y + 3,
                PulseColors.secondary()
        );
        ctx.fill(
                x + WW * 2 / 3,
                y,
                x + WW,
                y + 3,
                PulseColors.tertiary()
        );

        ctx.fill(x, y + 3, x + 126, y + WH, 0xFF101014);

        ctx.drawTextWithShadow(
                textRenderer,
                Text.literal("PULSEFX"),
                x + 18,
                y + 19,
                0xFFFFFFFF
        );

        ctx.drawTextWithShadow(
                textRenderer,
                Text.literal("VISUAL CLIENT"),
                x + 18,
                y + 35,
                0xFF85858D
        );

        for (int i = 0; i < CATEGORIES.length; i++) {
            int by = y + 82 + i * 48;
            boolean active = activeCategory.equals(CATEGORIES[i]);

            if (active) {
                ctx.fill(
                        x + 10,
                        by - 7,
                        x + 116,
                        by + 25,
                        a
                );
            } else if (mx >= x + 10 && mx <= x + 116
                    && my >= by - 7 && my <= by + 25) {
                ctx.fill(
                        x + 10,
                        by - 7,
                        x + 116,
                        by + 25,
                        0xFF292930
                );
            }

            ctx.drawTextWithShadow(
                    textRenderer,
                    Text.literal(CATEGORIES[i]),
                    x + 22,
                    by + 4,
                    active ? 0xFFFFFFFF : 0xFFB9B9C1
            );
        }

        ctx.drawTextWithShadow(
                textRenderer,
                Text.literal("Right Shift  •  Close"),
                x + 13,
                y + WH - 27,
                0xFF777780
        );

        ctx.drawTextWithShadow(
                textRenderer,
                Text.literal(activeCategory),
                x + 146,
                y + 20,
                0xFFFFFFFF
        );

        ctx.drawTextWithShadow(
                textRenderer,
                Text.literal("Клик по названию — настройки"),
                x + 146,
                y + 43,
                0xFF85858D
        );

        List<Feature> features = visible();

        int listX = x + 143;
        int listY = y + 76;
        int colW = 190;
        int rowH = 51;
        int rows = 6;

        int maxScroll = Math.max(
                0,
                (features.size() + 1) / 2 - rows
        );

        scroll = Math.min(scroll, maxScroll);

        for (int i = scroll * 2;
             i < features.size() && i < (scroll + rows) * 2;
             i++) {

            Feature f = features.get(i);

            int local = i - scroll * 2;
            int col = local / rows;
            int row = local % rows;

            int rx = listX + col * (colW + 8);
            int ry = listY + row * rowH;

            boolean hover = mx >= rx && mx <= rx + colW
                    && my >= ry && my <= ry + 43;

            ctx.fill(
                    rx,
                    ry,
                    rx + colW,
                    ry + 43,
                    selected == f
                            ? 0xFF303039
                            : hover ? 0xFF292930 : 0xFF202026
            );

            if (selected == f) {
                ctx.fill(rx, ry, rx + 2, ry + 43, a);
            }

            ctx.drawTextWithShadow(
                    textRenderer,
                    Text.literal(f.name()),
                    rx + 10,
                    ry + 9,
                    0xFFFFFFFF
            );

            String desc = f.description();

            if (desc.length() > 25) {
                desc = desc.substring(0, 22) + "...";
            }

            ctx.drawTextWithShadow(
                    textRenderer,
                    Text.literal(desc),
                    rx + 10,
                    ry + 25,
                    0xFF85858D
            );

            int sx = rx + colW - 42;
            int sy = ry + 12;

            ctx.fill(
                    sx,
                    sy,
                    sx + 30,
                    sy + 16,
                    f.enabled() ? a : 0xFF55555E
            );

            ctx.fill(
                    sx + (f.enabled() ? 17 : 2),
                    sy + 2,
                    sx + (f.enabled() ? 28 : 13),
                    sy + 14,
                    0xFFFFFFFF
            );
        }

        if (features.isEmpty()) {
            ctx.drawTextWithShadow(
                    textRenderer,
                    Text.literal("В этом разделе пока нет функций"),
                    listX + 10,
                    listY + 12,
                    0xFFAAAAAA
            );
        }

        if (selected != null
                && selected.category().equalsIgnoreCase(activeCategory)) {

            if (selected.name().equals("Friends")) {
                drawFriends(ctx, x + 545, y + 76, a);

            } else if (selected.name().equals("HUD")) {
                drawHudSettings(
                        ctx,
                        x + 545,
                        y + 76,
                        a,
                        selected
                );

            } else {
                drawSettings(
                        ctx,
                        x + 545,
                        y + 76,
                        selected,
                        a
                );
            }
        }

        if (waitingForBind) {
            ctx.fill(
                    x + 140,
                    y + WH - 38,
                    x + WW - 12,
                    y + WH - 12,
                    0xFF292930
            );

            ctx.drawTextWithShadow(
                    textRenderer,
                    Text.literal("НАЖМИ КЛАВИШУ ДЛЯ БИНДА — ESC ОТМЕНА"),
                    x + 151,
                    y + WH - 29,
                    0xFFFFFF55
            );
        }

        matrices.popMatrix();

        super.render(ctx, mx, my, delta);
    }

    private void drawHudSettings(
            DrawContext ctx,
            int px,
            int py,
            int a,
            Feature f
    ) {
        ctx.fill(px, py, px + 222, py + 300, 0xFF19191F);
        ctx.fill(px, py, px + 222, py + 2, a);

        ctx.drawTextWithShadow(
                textRenderer,
                Text.literal("HUD НАСТРОЙКИ"),
                px + 12,
                py + 12,
                a
        );

        ctx.drawTextWithShadow(
                textRenderer,
                Text.literal("Видимые строки"),
                px + 12,
                py + 32,
                0xFFCCCCD2
        );

        String[] labels = {
                "Ник",
                "Пинг",
                "FPS",
                "Таргет",
                "Время МСК"
        };

        boolean[] values = {
                f.showName(),
                f.showPing(),
                f.showFps(),
                f.showTarget(),
                f.showMskTime()
        };

        for (int i = 0; i < labels.length; i++) {
            int yy = py + 58 + i * 30;

            ctx.fill(
                    px + 10,
                    yy,
                    px + 212,
                    yy + 27,
                    0xFF292930
            );

            ctx.drawTextWithShadow(
                    textRenderer,
                    Text.literal(labels[i]),
                    px + 18,
                    yy + 9,
                    0xFFFFFFFF
            );

            ctx.fill(
                    px + 174,
                    yy + 6,
                    px + 204,
                    yy + 21,
                    values[i] ? a : 0xFF55555E
            );

            ctx.fill(
                    px + 174 + (values[i] ? 17 : 2),
                    yy + 8,
                    px + 185 + (values[i] ? 17 : 2),
                    yy + 19,
                    0xFFFFFFFF
            );
        }

        ctx.drawTextWithShadow(
                textRenderer,
                Text.literal("Окна цели и эффектов перемещаются отдельно"),
                px + 12,
                py + 225,
                0xFF85858D
        );
    }

    private void drawFriends(
            DrawContext ctx,
            int px,
            int py,
            int a
    ) {
        ctx.fill(px, py, px + 222, py + 300, 0xFF19191F);
        ctx.fill(px, py, px + 222, py + 2, a);

        ctx.drawTextWithShadow(
                textRenderer,
                Text.literal("FRIENDS"),
                px + 12,
                py + 12,
                a
        );

        ctx.drawTextWithShadow(
                textRenderer,
                Text.literal("Команды в чате:"),
                px + 12,
                py + 34,
                0xFFCCCCD2
        );

        ctx.drawTextWithShadow(
                textRenderer,
                Text.literal("/pulsefx friend add ник"),
                px + 12,
                py + 51,
                0xFFFFFFFF
        );

        ctx.drawTextWithShadow(
                textRenderer,
                Text.literal("/pulsefx friend remove ник"),
                px + 12,
                py + 68,
                0xFFFFFFFF
        );

        ctx.drawTextWithShadow(
                textRenderer,
                Text.literal("/pulsefx friend list"),
                px + 12,
                py + 85,
                0xFFFFFFFF
        );

        int i = 0;

        for (String friend : dev.pulsefx.friends.FriendsManager.all()) {
            if (i >= 9) {
                break;
            }

            ctx.drawTextWithShadow(
                    textRenderer,
                    Text.literal("• " + friend),
                    px + 12,
                    py + 111 + i * 18,
                    0xFF8DE28D
            );

            i++;
        }
    }

    private String colorName(String mode) {
        return switch (mode.toLowerCase(Locale.ROOT)) {
            case "red_yellow" -> "Красно-жёлтый";
            case "black_orange" -> "Чёрно-оранжевый";
            case "green_red_white" -> "Зелёно-красно-белый";
            case "yellow_green" -> "Жёлто-зелёный";
            case "blue" -> "Синий";
            case "yellow" -> "Жёлтый";
            case "acid" -> "Кислотный";
            case "white" -> "Белый";
            case "black" -> "Чёрный";
            case "burgundy" -> "Бордовый";
            case "orange" -> "Оранжевый";
            case "ocean" -> "Океан";
            default -> "Красный";
        };
    }

    private String[] sliderKeys(Feature f) {
        return switch (f.name()) {
            case "Target ESP", "Attack Particle", "World Particle" ->
                    new String[]{"size", "speed", "amount"};

            case "Jump Circle" ->
                    new String[]{"size", "amount"};

            case "Tape Mouse" ->
                    new String[]{"interval"};

            default ->
                    new String[0];
        };
    }

    private String sliderLabel(Feature f, String key) {
        if (key.equals("interval")) {
            return "Интервал (тики)";
        }

        if (key.equals("amount") && f.name().equals("Jump Circle")) {
            return "Время жизни (сек)";
        }

        if (key.equals("amount") && f.name().equals("Target ESP")) {
            return "Плотность";
        }

        return switch (key) {
            case "size" -> "Размер";
            case "speed" -> "Скорость";
            default -> "Количество";
        };
    }

    private double sliderValue(Feature f, String key) {
        return switch (key) {
            case "size" -> f.size();
            case "speed" -> f.speed();
            case "amount" -> f.amount();
            case "interval" -> f.intervalTicks();
            default -> 0;
        };
    }

    private double sliderMin(Feature f, String key) {
        if (key.equals("interval")) {
            return 1;
        }

        if (key.equals("size") && f.name().equals("Jump Circle")) {
            return 1;
        }

        if (key.equals("amount") && f.name().equals("Jump Circle")) {
            return 2;
        }

        if (key.equals("speed") && f.name().equals("Target ESP")) {
            return 1;
        }

        return key.equals("size") || key.equals("speed") ? 0.1 : 1;
    }

    private double sliderMax(Feature f, String key) {
        if (key.equals("interval")) {
            return 100;
        }

        if (key.equals("size")) {
            return f.name().equals("Jump Circle") ? 3 : 5;
        }

        if (key.equals("speed")) {
            return f.name().equals("Target ESP")
                    || f.name().equals("World Particle") ? 10 : 5;
        }

        if (key.equals("amount")) {
            return f.name().equals("Jump Circle") ? 5
                    : f.name().equals("Target ESP") ? 5
                    : f.name().equals("Attack Particle") ? 45 : 250;
        }

        return 1;
    }

    private boolean hasMode(Feature f) {
        return switch (f.name()) {
            case "Target ESP",
                 "Attack Particle",
                 "World Particle",
                 "World Time",
                 "Client Color" -> true;

            default -> false;
        };
    }

    private void drawSettings(
            DrawContext ctx,
            int px,
            int py,
            Feature f,
            int a
    ) {
        ctx.fill(px, py, px + 222, py + 300, 0xFF19191F);
        ctx.fill(px, py, px + 222, py + 2, a);

        ctx.drawTextWithShadow(
                textRenderer,
                Text.literal("НАСТРОЙКИ"),
                px + 12,
                py + 12,
                a
        );

        ctx.drawTextWithShadow(
                textRenderer,
                Text.literal(f.name()),
                px + 12,
                py + 30,
                0xFFFFFFFF
        );

        ctx.drawTextWithShadow(
                textRenderer,
                Text.literal(f.enabled() ? "Включено" : "Выключено"),
                px + 12,
                py + 47,
                f.enabled() ? 0xFF8DE28D : 0xFFAAAAAA
        );

        String[] keys = sliderKeys(f);

        for (int i = 0; i < keys.length; i++) {
            String key = keys[i];
            int offset = 70 + i * 58;

            slider(
                    ctx,
                    px,
                    py + offset,
                    sliderLabel(f, key),
                    sliderValue(f, key),
                    sliderMin(f, key),
                    sliderMax(f, key),
                    a
            );
        }

        if (hasMode(f)) {
            String modeText;

            if (f.name().equals("Client Color")) {
                modeText = "Цвет: " + colorName(f.mode()) + " [клик]";
            } else {
                modeText = "Режим: " + f.mode() + " [клик]";
            }

            ctx.drawTextWithShadow(
                    textRenderer,
                    Text.literal(modeText),
                    px + 12,
                    py + 270,
                    0xFFCCCCD2
            );
        }

        ctx.drawTextWithShadow(
                textRenderer,
                Text.literal("СКМ по функции: бинд"),
                px + 12,
                py + 286,
                0xFF85858D
        );
    }

    private void slider(
            DrawContext ctx,
            int px,
            int py,
            String label,
            double value,
            double min,
            double max,
            int a
    ) {
        int bx = px + 12;
        int by = py + 24;
        int bw = 196;

        ctx.drawTextWithShadow(
                textRenderer,
                Text.literal(
                        label + ": "
                                + String.format(Locale.ROOT, "%.1f", value)
                ),
                px + 12,
                py + 5,
                0xFFE0E0E5
        );

        ctx.fill(
                bx,
                by,
                bx + bw,
                by + 5,
                0xFF45454E
        );

        int fw = (int) (bw * Math.max(
                0,
                Math.min(1, (value - min) / (max - min))
        ));

        ctx.fill(bx, by, bx + fw, by + 5, a);

        ctx.fill(
                bx + fw - 4,
                by - 3,
                bx + fw + 4,
                by + 8,
                0xFFFFFFFF
        );
    }

    private void updateSlider(double mx, double my) {
        if (selected == null) {
            return;
        }

        int px = left() + 545;
        int py = top() + 76;

        String[] keys = sliderKeys(selected);

        for (int i = 0; i < keys.length; i++) {
            int by = py + 70 + i * 58 + 24;

            if (my >= by - 7 && my <= by + 10) {
                String key = keys[i];

                double r = Math.max(
                        0,
                        Math.min(1, (mx - (px + 12)) / 196.0)
                );

                double value = sliderMin(selected, key)
                        + r * (
                                sliderMax(selected, key)
                                        - sliderMin(selected, key)
                        );

                switch (key) {
                    case "size" -> selected.setSize(value);
                    case "speed" -> selected.setSpeed(value);
                    case "amount" -> selected.setAmount(value);
                    case "interv
