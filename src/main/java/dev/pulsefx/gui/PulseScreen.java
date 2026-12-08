package dev.pulsefx.gui;

import dev.pulsefx.config.ConfigManager;
import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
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
    private static final String[] CATEGORIES = {"VISUALS", "HUD", "RENDER"};
    private static final String[] THEMES = {"Красно-чёрная", "Оранжево-жёлтая", "Красно-белая", "Лаймово-зелёная"};
    private static final int WW = 780, WH = 420;
    private static final float UI_SCALE = 0.60f; // меню на 40% меньше
    private double logicalX(double value) { return width / 2.0 + (value - width / 2.0) / UI_SCALE; }
    private double logicalY(double value) { return height / 2.0 + (value - height / 2.0) / UI_SCALE; }
    private String activeCategory = "VISUALS";
    private Feature selected;
    private boolean waitingForBind;
    private int scroll;

    public PulseScreen() { super(Text.literal("PulseFX")); }
    private int left() { return width / 2 - WW / 2; }
    private int top() { return height / 2 - WH / 2; }
    private int accent() {
        return switch (ConfigManager.theme) {
            case "Оранжево-жёлтая" -> 0xFFFFA12B;
            case "Красно-белая" -> 0xFFFF5555;
            case "Лаймово-зелёная" -> 0xFF9BEA35;
            default -> 0xFFE53945;
        };
    }
    private List<Feature> visible() {
        List<Feature> list = new ArrayList<>();
        for (Feature f : FeatureManager.all())
            if (f.category().equalsIgnoreCase(activeCategory)) list.add(f);
        return list;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        var matrices = ctx.getMatrices();
        matrices.push();
        matrices.translate(width / 2.0, height / 2.0, 0.0);
        matrices.scale(UI_SCALE, UI_SCALE, 1.0f);
        matrices.translate(-width / 2.0, -height / 2.0, 0.0);
        int x = left(), y = top(), a = accent();
        ctx.fill(0, 0, width, height, 0x99000000);
        ctx.fill(x, y, x + WW, y + WH, 0xF0141419);
        ctx.fill(x, y, x + WW, y + 3, a);
        ctx.fill(x, y + 3, x + 126, y + WH, 0xFF101014);
        ctx.drawTextWithShadow(textRenderer, Text.literal("PULSEFX"), x + 18, y + 19, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, Text.literal("VISUAL CLIENT"), x + 18, y + 35, 0xFF85858D);

        for (int i = 0; i < CATEGORIES.length; i++) {
            int by = y + 82 + i * 48;
            boolean active = activeCategory.equals(CATEGORIES[i]);
            if (active) ctx.fill(x + 10, by - 7, x + 116, by + 25, a);
            else if (mx >= x + 10 && mx <= x + 116 && my >= by - 7 && my <= by + 25)
                ctx.fill(x + 10, by - 7, x + 116, by + 25, 0xFF292930);
            ctx.drawTextWithShadow(textRenderer, Text.literal(CATEGORIES[i]), x + 22, by + 4,
                    active ? 0xFFFFFFFF : 0xFFB9B9C1);
        }
        ctx.drawTextWithShadow(textRenderer, Text.literal("Right Shift  •  Close"),
                x + 13, y + WH - 27, 0xFF777780);

        ctx.drawTextWithShadow(textRenderer, Text.literal(activeCategory), x + 146, y + 20, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, Text.literal("Тема: " + ConfigManager.theme + " [T]"),
                x + 350, y + 20, a);
        ctx.drawTextWithShadow(textRenderer, Text.literal("Клик по названию — настройки"),
                x + 146, y + 43, 0xFF85858D);

        List<Feature> features = visible();
        int listX = x + 143, listY = y + 76, colW = 190, rowH = 51, rows = 6;
        int maxScroll = Math.max(0, (features.size() + 1) / 2 - rows);
        scroll = Math.min(scroll, maxScroll);
        for (int i = scroll * 2; i < features.size() && i < (scroll + rows) * 2; i++) {
            Feature f = features.get(i);
            int local = i - scroll * 2, col = local / rows, row = local % rows;
            int rx = listX + col * (colW + 8), ry = listY + row * rowH;
            boolean hover = mx >= rx && mx <= rx + colW && my >= ry && my <= ry + 43;
            ctx.fill(rx, ry, rx + colW, ry + 43,
                    selected == f ? 0xFF303039 : hover ? 0xFF292930 : 0xFF202026);
            if (selected == f) ctx.fill(rx, ry, rx + 2, ry + 43, a);
            ctx.drawTextWithShadow(textRenderer, Text.literal(f.name()), rx + 10, ry + 9, 0xFFFFFFFF);
            String desc = f.description();
            if (desc.length() > 25) desc = desc.substring(0, 22) + "...";
            ctx.drawTextWithShadow(textRenderer, Text.literal(desc), rx + 10, ry + 25, 0xFF85858D);
            int sx = rx + colW - 42, sy = ry + 12;
            ctx.fill(sx, sy, sx + 30, sy + 16, f.enabled() ? a : 0xFF55555E);
            ctx.fill(sx + (f.enabled() ? 17 : 2), sy + 2,
                    sx + (f.enabled() ? 28 : 13), sy + 14, 0xFFFFFFFF);
        }
        if (features.isEmpty())
            ctx.drawTextWithShadow(textRenderer, Text.literal("В этом разделе пока нет функций"),
                    listX + 10, listY + 12, 0xFFAAAAAA);

        if (selected != null && selected.category().equalsIgnoreCase(activeCategory))
            drawSettings(ctx, x + 545, y + 76, selected, a);

        if (waitingForBind) {
            ctx.fill(x + 140, y + WH - 38, x + WW - 12, y + WH - 12, 0xFF292930);
            ctx.drawTextWithShadow(textRenderer, Text.literal("НАЖМИ КЛАВИШУ ДЛЯ БИНДА — ESC ОТМЕНА"),
                    x + 151, y + WH - 29, 0xFFFFFF55);
        }
        matrices.pop();
        super.render(ctx, mx, my, delta);
    }

    private void drawSettings(DrawContext ctx, int px, int py, Feature f, int a) {
        ctx.fill(px, py, px + 222, py + 300, 0xFF19191F);
        ctx.fill(px, py, px + 222, py + 2, a);
        ctx.drawTextWithShadow(textRenderer, Text.literal("НАСТРОЙКИ"), px + 12, py + 12, a);
        ctx.drawTextWithShadow(textRenderer, Text.literal(f.name()), px + 12, py + 30, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, Text.literal(f.enabled() ? "Включено" : "Выключено"),
                px + 12, py + 47, f.enabled() ? 0xFF8DE28D : 0xFFAAAAAA);
        slider(ctx, px, py + 78, "Размер", f.size(), 0.1, 5, a);
        slider(ctx, px, py + 125, "Скорость", f.speed(), 0.1, 5, a);
        slider(ctx, px, py + 172, "Количество", f.amount(), 1, 100, a);
        slider(ctx, px, py + 219, "Толщина", f.thickness(), 0.5, 5, a);
        ctx.drawTextWithShadow(textRenderer, Text.literal("Режим: " + f.mode() + " [клик]"),
                px + 12, py + 270, 0xFFCCCCD2);
        ctx.drawTextWithShadow(textRenderer, Text.literal("СКМ по функции: бинд"),
                px + 12, py + 286, 0xFF85858D);
    }

    private void slider(DrawContext ctx, int px, int py, String label,
                        double value, double min, double max, int a) {
        int bx = px + 12, by = py + 24, bw = 196;
        ctx.drawTextWithShadow(textRenderer,
                Text.literal(label + ": " + String.format(Locale.ROOT, "%.1f", value)),
                px + 12, py + 5, 0xFFE0E0E5);
        ctx.fill(bx, by, bx + bw, by + 5, 0xFF45454E);
        int fw = (int) (bw * Math.max(0, Math.min(1, (value - min) / (max - min))));
        ctx.fill(bx, by, bx + fw, by + 5, a);
        ctx.fill(bx + fw - 4, by - 3, bx + fw + 4, by + 8, 0xFFFFFFFF);
    }

    private void updateSlider(double mx, double my) {
        if (selected == null) return;
        int px = left() + 545, py = top() + 76;
        int[] offsets = {78, 125, 172, 219};
        for (int i = 0; i < offsets.length; i++) {
            int by = py + offsets[i] + 24;
            if (my >= by - 7 && my <= by + 10) {
                double r = Math.max(0, Math.min(1, (mx - (px + 12)) / 196.0));
                switch (i) {
                    case 0 -> selected.setSize(0.1 + r * 4.9);
                    case 1 -> selected.setSpeed(0.1 + r * 4.9);
                    case 2 -> selected.setAmount(1 + r * 99);
                    case 3 -> selected.setThickness(0.5 + r * 4.5);
                }
                ConfigManager.save();
                return;
            }
        }
    }

    private boolean inSettings(int mx, int my) {
        int px = left() + 545, py = top() + 76;
        return mx >= px && mx <= px + 222 && my >= py && my <= py + 300;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int mx = (int) logicalX(click.x()), my = (int) logicalY(click.y()), button = click.button();
        int x = left(), y = top();
        if (waitingForBind) return true;

        if (button == 0 && mx >= x + 10 && mx <= x + 116) {
            for (int i = 0; i < CATEGORIES.length; i++) {
                int by = y + 82 + i * 48;
                if (my >= by - 7 && my <= by + 25) {
                    activeCategory = CATEGORIES[i]; selected = null; scroll = 0; return true;
                }
            }
        }

        List<Feature> features = visible();
        int lx = x + 143, ly = y + 76, cw = 190, rh = 51, rows = 6;
        if (button == 0 && mx >= lx && mx <= lx + cw * 2 + 8) {
            int col = (mx - lx) / (cw + 8), row = (my - ly) / rh;
            if (col >= 0 && col < 2 && row >= 0 && row < rows) {
                int index = scroll * 2 + col * rows + row;
                if (index < features.size()) {
                    Feature f = features.get(index);
                    int rx = lx + col * (cw + 8), switchX = rx + cw - 42;
                    if (mx >= switchX && mx <= switchX + 34 && my >= ly + row * rh && my <= ly + row * rh + 43) {
                        f.toggle(); ConfigManager.save();
                    } else selected = selected == f ? null : f;
                    return true;
                }
            }
        }

        if (button == 0 && selected != null && inSettings(mx, my)) {
            int px = x + 545, py = y + 76;
            for (int off : new int[]{78, 125, 172, 219}) {
                int by = py + off + 24;
                if (my >= by - 7 && my <= by + 10 && mx >= px + 8 && mx <= px + 214) {
                    updateSlider(mx, my); return true;
                }
            }
            if (my >= py + 263 && my <= py + 294) {
                if (selected.name().equals("Target ESP"))
                    selected.setMode(selected.mode().equalsIgnoreCase("souls") ? "client" : "souls");
                else selected.setMode(selected.mode().equalsIgnoreCase("stars") ? "snow" : "stars");
                ConfigManager.save(); return true;
            }
            return true;
        }

        if (button == 2) {
            int row = (my - (y + 76)) / 51, col = (mx - (x + 143)) / 198;
            int index = scroll * 2 + col * 6 + row;
            if (col >= 0 && col < 2 && row >= 0 && row < 6 && index >= 0 && index < features.size()) {
                selected = features.get(index); waitingForBind = true; return true;
            }
        }
        if (button == 0 && selected != null && !inSettings(mx, my)) selected = null;
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        double mx = logicalX(click.x());
        double my = logicalY(click.y());
        if (click.button() == 0 && selected != null) {
            updateSlider(mx, my);
            return true;
        }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        int max = Math.max(0, (visible().size() + 1) / 2 - 6);
        scroll = Math.max(0, Math.min(max, scroll + (vertical < 0 ? 1 : -1)));
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.key();
        if (waitingForBind && selected != null) {
            if (key == GLFW.GLFW_KEY_ESCAPE) selected.setKeyCode(0);
            else selected.setKeyCode(key);
            waitingForBind = false; ConfigManager.save(); return true;
        }
        if (key == GLFW.GLFW_KEY_T) {
            int i = java.util.Arrays.asList(THEMES).indexOf(ConfigManager.theme);
            ConfigManager.theme = THEMES[(i + 1) % THEMES.length]; ConfigManager.save(); return true;
        }
        if (key == GLFW.GLFW_KEY_S) { ConfigManager.save(); return true; }
        return super.keyPressed(input);
    }

    @Override public boolean shouldPause() { return false; }
}
        if (key == GLFW.GLFW_KEY_S) { ConfigManager.save(); return true; }
        return super.keyPressed(input);
    }

    @Override public boolean shouldPause() { return false; }
}
