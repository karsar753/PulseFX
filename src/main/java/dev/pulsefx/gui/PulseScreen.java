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

import java.util.List;

public final class PulseScreen extends Screen {
    private Feature selected;
    private boolean waitingForBind;
    private int scroll;
    private static final String[] THEMES = {"Красно-чёрная", "Оранжево-жёлтая", "Красно-белая", "Лаймово-зелёная"};

    public PulseScreen() { super(Text.literal("PulseFX")); }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x99000000); // Затемнение без blur: предотвращает конфликт размытия в 1.21.10
        int x = width / 2 - 205, y = height / 2 - 150, w = 410, h = 300;
        int accent = accent();
        ctx.fill(x, y, x+w, y+h, 0xF018181D);
        ctx.fill(x, y, x+w, y+3, accent);
        ctx.drawTextWithShadow(textRenderer, Text.literal("PULSEFX"), x+14, y+12, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, Text.literal("VISUAL CLIENT  •  1.21.10"), x+100, y+14, 0xFFAAAAAA);
        ctx.drawTextWithShadow(textRenderer, Text.literal("ТЕМА: " + ConfigManager.theme), x+14, y+34, accent);
        ctx.drawTextWithShadow(textRenderer, Text.literal("[T] тема  [S] сохранить  [+/-] размер  [,/.] скорость  [M] тип"), x+14, y+49, 0xFFBBBBBB);
        if (selected != null) {
            ctx.fill(x+10, y+61, x+w-10, y+84, 0xEE101014);
            ctx.drawTextWithShadow(textRenderer, Text.literal(selected.description()), x+16, y+68, 0xFFFFFFFF);
        }

        List<Feature> list = FeatureManager.all();
        int rowY = y + 94;
        for (int i = scroll; i < Math.min(list.size(), scroll + 8); i++) {
            Feature f = list.get(i);
            int ry = rowY + (i-scroll)*22;
            boolean hover = mouseX >= x+12 && mouseX <= x+205 && mouseY >= ry-3 && mouseY <= ry+16;
            ctx.fill(x+10, ry-4, x+208, ry+16, hover ? 0xFF303039 : 0xFF222229);
            ctx.drawTextWithShadow(textRenderer, Text.literal((f.enabled() ? "● " : "○ ") + f.name()), x+16, ry, f.enabled()?accent:0xFFBBBBBB);
            if (hover) selected = f;
        }
        int sx = x+222;
        ctx.drawTextWithShadow(textRenderer, Text.literal("НАСТРОЙКИ"), sx, y+73, accent);
        if (selected != null) {
            ctx.drawTextWithShadow(textRenderer, Text.literal(selected.name()), sx, y+91, 0xFFFFFFFF);
            ctx.drawTextWithShadow(textRenderer, Text.literal("Размер: " + String.format("%.1f", selected.size()) + "  [- / +]"), sx, y+110, 0xFFDDDDDD);
            ctx.drawTextWithShadow(textRenderer, Text.literal("Скорость: " + String.format("%.1f", selected.speed()) + "  [< / >]"), sx, y+128, 0xFFDDDDDD);
            ctx.drawTextWithShadow(textRenderer, Text.literal("Количество: " + (int)selected.amount() + "  [[ / ]]"), sx, y+146, 0xFFDDDDDD);
            ctx.drawTextWithShadow(textRenderer, Text.literal("Тип: " + selected.mode() + "  [M]"), sx, y+164, 0xFFDDDDDD);
            ctx.drawTextWithShadow(textRenderer, Text.literal("Бинд: " + (selected.keyCode()==0 ? "нет" : keyName(selected.keyCode()))), sx, y+182, 0xFFDDDDDD);
            if (selected.name().equals("HUD")) {
                ctx.drawTextWithShadow(textRenderer, Text.literal("F1 FPS: " + onOff(selected.showFps()) + "  F2 Ping: " + onOff(selected.showPing())), sx, y+201, 0xFFBBBBBB);
                ctx.drawTextWithShadow(textRenderer, Text.literal("F3 Nick: " + onOff(selected.showName()) + "  F4 Target: " + onOff(selected.showTarget())), sx, y+218, 0xFFBBBBBB);
            } else if (selected.name().equals("Target ESP")) {
                ctx.drawTextWithShadow(textRenderer, Text.literal("Режим: " + selected.mode() + " [M]"), sx, y+201, 0xFFBBBBBB);
            } else if (selected.name().equals("China Hat")) {
                ctx.drawTextWithShadow(textRenderer, Text.literal("Отображается только на друзьях"), sx, y+201, 0xFFBBBBBB);
            } else if (selected.name().equals("Hit Sounds")) {
                ctx.drawTextWithShadow(textRenderer, Text.literal("Громкость: " + String.format("%.0f%%", Math.min(100, selected.size() * 20))), sx, y+199, 0xFFBBBBBB);
                ctx.drawTextWithShadow(textRenderer, Text.literal("Тон: " + String.format("%.2f", 0.75 + selected.speed() * 0.25)), sx, y+216, 0xFFBBBBBB);
                ctx.drawTextWithShadow(textRenderer, Text.literal("ВЫБОР ЗВУКА — НАЖМИ"), sx, y+233, accent);
                String[] sounds = {"classic", "pop", "bell", "click"};
                String[] labels = {"Classic", "Pop", "Bell", "Click"};
                for (int i = 0; i < sounds.length; i++) {
                    int bx = sx + (i % 2) * 84;
                    int by = y + 249 + (i / 2) * 21;
                    boolean hover = mouseX >= bx && mouseX <= bx + 79 && mouseY >= by && mouseY <= by + 17;
                    boolean active = selected.mode().equalsIgnoreCase(sounds[i]);
                    int fill = active ? accent : (hover ? 0xFF41414B : 0xFF292930);
                    ctx.fill(bx, by, bx + 79, by + 17, fill);
                    ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(labels[i]), bx + 39, by + 4, active ? 0xFF101014 : 0xFFFFFFFF);
                }
            }
            ctx.drawTextWithShadow(textRenderer, Text.literal("СКМ по функции → клавиша"),
                    selected.name().equals("Hit Sounds") ? x+14 : sx,
                    y+276, 0xFFAAAAAA);
        } else {
            ctx.drawTextWithShadow(textRenderer, Text.literal("Наведи курсор на функцию"), sx, y+100, 0xFFBBBBBB);
        }
        if (waitingForBind) ctx.drawTextWithShadow(textRenderer, Text.literal("НАЖМИ КЛАВИШУ ДЛЯ БИНДА (ESC — отмена)"), x+14, y+h-23, 0xFFFFFF55);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        int x = width/2-205, y = height/2-150;
        int rowY = y+94;
        if (button == 0 && selected != null && selected.name().equals("Hit Sounds")) {
            int sx = x + 222;
            String[] sounds = {"classic", "pop", "bell", "click"};
            for (int i = 0; i < sounds.length; i++) {
                int bx = sx + (i % 2) * 84;
                int by = y + 249 + (i / 2) * 21;
                if (mouseX >= bx && mouseX <= bx + 79 && mouseY >= by && mouseY <= by + 17) {
                    selected.setMode(sounds[i]);
                    ConfigManager.save();
                    return true;
                }
            }
        }
        if (button == 0 && mouseX >= x+10 && mouseX <= x+208) {
            int index = (int)((mouseY-(rowY-4))/22)+scroll;
            if (index >= 0 && index < FeatureManager.all().size()) {
                selected = FeatureManager.all().get(index);
                selected.toggle(); ConfigManager.save(); return true;
            }
        }
        if (button == 2 && selected != null) { waitingForBind = true; return true; }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int maxScroll = Math.max(0, FeatureManager.all().size() - 8);
        scroll = Math.max(0, Math.min(maxScroll, scroll + (verticalAmount < 0 ? 1 : -1)));
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int keyCode = input.key();
        int scanCode = input.scancode();
        int modifiers = input.modifiers();
        if (waitingForBind && selected != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) selected.setKeyCode(0);
            else selected.setKeyCode(keyCode);
            waitingForBind = false; ConfigManager.save(); return true;
        }
        if (keyCode == GLFW.GLFW_KEY_T) {
            int i = java.util.Arrays.asList(THEMES).indexOf(ConfigManager.theme);
            ConfigManager.theme = THEMES[(i+1)%THEMES.length]; ConfigManager.save(); return true;
        }
        if (keyCode == GLFW.GLFW_KEY_S) { ConfigManager.save(); return true; }
        if (selected != null && (keyCode == GLFW.GLFW_KEY_PERIOD)) {
            selected.setSpeed(selected.speed()+0.1); ConfigManager.save(); return true;
        }
        if (selected != null && (keyCode == GLFW.GLFW_KEY_COMMA)) {
            selected.setSpeed(selected.speed()-0.1); ConfigManager.save(); return true;
        }
        if (selected != null && keyCode == GLFW.GLFW_KEY_M) {
            if (selected.name().equals("Target ESP")) selected.setMode(selected.mode().equalsIgnoreCase("souls") ? "client" : "souls");
            else if (selected.name().equals("Hit Sounds")) return true;
            else selected.setMode(selected.mode().equalsIgnoreCase("stars") ? "snow" : "stars");
            ConfigManager.save(); return true;
        }
        if (selected != null && selected.name().equals("HUD")) {
            if (keyCode == GLFW.GLFW_KEY_F1) selected.setShowFps(!selected.showFps());
            else if (keyCode == GLFW.GLFW_KEY_F2) selected.setShowPing(!selected.showPing());
            else if (keyCode == GLFW.GLFW_KEY_F3) selected.setShowName(!selected.showName());
            else if (keyCode == GLFW.GLFW_KEY_F4) selected.setShowTarget(!selected.showTarget());
            else return super.keyPressed(input);
            ConfigManager.save(); return true;
        }
        if (selected != null && keyCode == GLFW.GLFW_KEY_LEFT_BRACKET) {
            selected.setAmount(selected.amount()-1); ConfigManager.save(); return true;
        }
        if (selected != null && keyCode == GLFW.GLFW_KEY_RIGHT_BRACKET) {
            selected.setAmount(selected.amount()+1); ConfigManager.save(); return true;
        }
        if (selected != null && (keyCode == GLFW.GLFW_KEY_EQUAL || keyCode == GLFW.GLFW_KEY_KP_ADD)) {
            selected.setSize(selected.size()+0.1); ConfigManager.save(); return true;
        }
        if (selected != null && (keyCode == GLFW.GLFW_KEY_MINUS || keyCode == GLFW.GLFW_KEY_KP_SUBTRACT)) {
            selected.setSize(selected.size()-0.1); ConfigManager.save(); return true;
        }
        return super.keyPressed(input);
    }

    @Override public boolean shouldPause() { return false; }

    private static String onOff(boolean value) { return value ? "ON" : "OFF"; }
    private static String keyName(int key) {
        String name = GLFW.glfwGetKeyName(key, 0);
        if (name != null) return name.toUpperCase(java.util.Locale.ROOT);
        return "KEY " + key;
    }

    private int accent() {
        return switch (ConfigManager.theme) {
            case "Оранжево-жёлтая" -> 0xFFFFB52E;
            case "Красно-белая" -> 0xFFFF5555;
            case "Лаймово-зелёная" -> 0xFF9BEA35;
            default -> 0xFFE53945;
        };
    }
}
