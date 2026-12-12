
package dev.pulsefx.gui;

import dev.pulsefx.config.ConfigManager;
import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.render.PulseColors;
import dev.pulsefx.render.PulseDraw;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PulseScreen extends Screen {

    private static final int WW = 760;
    private static final int WH = 500;

    private int selectedCategory = 0;
    private Feature selectedFeature = null;

    private double scroll = 0;
    private boolean waitingForBind = false;

    private final String[] categories = {
            "COMBAT", "MOVEMENT", "RENDER", "PLAYER", "MISC"
    };

    public PulseScreen() {
        super(Text.literal("PulseFX"));
    }

    // ФУНКЦИЯ МЕНЮ: вычисление левой координаты окна.
    private int left() {
        return (width - WW) / 2;
    }

    // ФУНКЦИЯ МЕНЮ: вычисление верхней координаты окна.
    private int top() {
        return (height - WH) / 2;
    }

    // ФУНКЦИЯ МЕНЮ: проверка принадлежности функции выбранной категории.
    private boolean inCategory(Feature f) {
        return f.category().equalsIgnoreCase(categories[selectedCategory]);
    }

    // ФУНКЦИЯ МЕНЮ: получение функций текущей категории.
    private List<Feature> categoryFeatures() {
        List<Feature> result = new ArrayList<>();

        for (Feature feature : FeatureManager.all()) {
            if (inCategory(feature)) {
                result.add(feature);
            }
        }

        return result;
    }

    // ФУНКЦИЯ МЕНЮ: отрисовка главного окна PulseFX.
    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int x = left();
        int y = top();

        ctx.fill(0, 0, width, height, 0x99000000);

        ctx.fill(x, y, x + WW, y + WH, 0xFF111116);
        ctx.fill(x, y, x + WW, y + 42, 0xFF19191F);

        ctx.drawTextWithShadow(textRenderer,
                Text.literal("PulseFX"),
                x + 16, y + 15, PulseColors.accent());

        ctx.drawTextWithShadow(textRenderer,
                Text.literal("CLIENT"),
                x + 82, y + 15, 0xFF777780);

        // ФУНКЦИЯ МЕНЮ: отрисовка категорий.
        int categoryY = y + 58;

        for (int i = 0; i < categories.length; i++) {
            int cy = categoryY + i * 36;
            boolean selected = selectedCategory == i;

            int color = selected ? PulseColors.accent() : 0xFF777780;

            ctx.fill(x + 12, cy - 4, x + 132, cy + 26,
                    selected ? 0xFF25252D : 0xFF17171C);

            ctx.drawTextWithShadow(textRenderer,
                    Text.literal(categories[i]),
                    x + 22, cy + 5, color);
        }

        // ФУНКЦИЯ МЕНЮ: отрисовка списка функций.
        ctx.fill(x + 145, y + 54, x + 375, y + WH - 12, 0xFF17171C);

        List<Feature> features = categoryFeatures();

        int listY = y + 66;
        int rowHeight = 34;

        for (int i = 0; i < features.size(); i++) {
            Feature feature = features.get(i);
            int fy = listY + i * rowHeight - (int) scroll;

            if (fy < y + 54 || fy > y + WH - 25) {
                continue;
            }

            boolean selected = feature == selectedFeature;

            ctx.fill(x + 151, fy - 4, x + 369, fy + 26,
                    selected ? 0xFF292930 : 0xFF1D1D23);

            ctx.drawTextWithShadow(textRenderer,
                    Text.literal(feature.name()),
                    x + 160, fy + 5, selected ? PulseColors.accent() : 0xFFE0E0E0);

            int toggleColor = feature.enabled()
                    ? PulseColors.accent()
                    : 0xFF55555D;

            ctx.fill(x + 338, fy + 3, x + 360, fy + 19, toggleColor);
        }

        // ФУНКЦИЯ МЕНЮ: отрисовка панели выбранной функции.
        if (selectedFeature != null) {
            Feature selected = selectedFeature;

            if (selected.name().equals("Friends")) {
                drawFriends(ctx, x + 545, y + 76, 1.0f);
            } else if (selected.name().equals("HUD")) {
                drawHudSettings(ctx, x + 545, y + 76, 1.0f, selected);
            } else if (hasSettingsPanel(selected)) {
                drawSettings(ctx, x + 545, y + 76, selected, 1.0f);
            }
        }

        // ФУНКЦИЯ БИНДОВ: подсказка при назначении клавиши.
        if (waitingForBind) {
            ctx.fill(x + 140, y + WH - 38,
                    x + WW - 12, y + WH - 12, 0xFF292930);

            ctx.drawTextWithShadow(textRenderer,
                    Text.literal("НАЖМИ КЛАВИШУ ДЛЯ БИНДА — ESC ОТМЕНА"),
                    x + 151, y + WH - 29, 0xFFFFFF55);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    // ФУНКЦИЯ МЕНЮ: проверка, нужна ли функции отдельная панель настроек.
    private boolean hasSettingsPanel(Feature f) {
        return !java.util.Set.of(
                "No Fire", "Target Info", "Item Cooldown", "Potions List",
                "Armor Display", "Hit Color", "Totem Tracker", "Kill Tracker",
                "Fast EXP", "Zoom", "Item Physics"
        ).contains(f.name());
    }

    // ФУНКЦИЯ Client Color: проверка наличия выбора цветовой темы.
    private boolean hasModeSelector(Feature f) {
        return f.name().equals("Client Color");
    }

    // ФУНКЦИЯ Client Color: перевод названия цветовой темы на русский.
    private String modeLabel(Feature f) {
        if (f.name().equals("Client Color")) {
            return switch (f.mode().toLowerCase(Locale.ROOT)) {
                case "red" -> "Красный";
                case "blue" -> "Синий";
                case "yellow" -> "Жёлтый";
                case "acid" -> "Кислотный";
                case "white" -> "Белый";
                case "black" -> "Чёрный";
                case "burgundy" -> "Бордовый";
                case "orange" -> "Оранжевый";
                case "ocean" -> "Океан";
                case "cyan" -> "Голубой";
                case "beige" -> "Бежевый";
                case "dark_green" -> "Тёмно-зелёный";
                case "pink" -> "Розовый";
                case "brown" -> "Коричневый";
                case "lemon" -> "Лимонный";
                case "purple" -> "Фиолетовый";
                case "crystal" -> "Кристальный";
                case "neon" -> "Неоновый";
                default -> f.mode();
            };
        }

        return f.mode();
    }

    // ФУНКЦИЯ МЕНЮ: отрисовка настроек функции.
    private void drawSettings(DrawContext ctx, int x, int y, Feature f, float a) {
        ctx.drawTextWithShadow(textRenderer,
                Text.literal(f.name()),
                x, y, 0xFFFFFFFF);

        ctx.drawTextWithShadow(textRenderer,
                Text.literal(f.description()),
                x, y + 20, 0xFF888890);

        int lineY = y + 52;

        // ФУНКЦИЯ Client Color: отображение выбранного цвета.
        if (hasModeSelector(f)) {
            ctx.drawTextWithShadow(textRenderer,
                    Text.literal("Цвет: " + modeLabel(f)),
                    x, lineY, PulseColors.accent());
        }

        // ФУНКЦИЯ МЕНЮ: отображение режима функции.
        if (!f.mode().isEmpty()) {
            ctx.drawTextWithShadow(textRenderer,
                    Text.literal("Режим: " + f.mode()),
                    x, lineY + 24, 0xFFE0E0E0);
        }
    }

    // ФУНКЦИЯ FRIENDS: отрисовка панели друзей.
    private void drawFriends(DrawContext ctx, int x, int y, float a) {
        ctx.drawTextWithShadow(textRenderer,
                Text.literal("Friends"),
                x, y, 0xFFFFFFFF);
    }

    // ФУНКЦИЯ HUD: отрисовка настроек HUD.
    private void drawHudSettings(
            DrawContext ctx,
            int x,
            int y,
            float a,
            Feature selected
    ) {
        ctx.drawTextWithShadow(textRenderer,
                Text.literal("HUD"),
                x, y, 0xFFFFFFFF);
    }

    // ФУНКЦИЯ МЕНЮ: преобразование координаты мыши по X.
    private double logicalX(double x) {
        return x;
    }

    // ФУНКЦИЯ МЕНЮ: преобразование координаты мыши по Y.
    private double logicalY(double y) {
        return y;
    }

    // ФУНКЦИЯ МЕНЮ: проверка попадания мыши в панель настроек.
    private boolean insideSettings(int mx, int my) {
        int px = left() + 545;
        int py = top() + 76;
        int height = selectedFeature != null
                && selectedFeature.name().equals("View Model") ? 400 : 300;

        return selectedFeature != null && hasSettingsPanel(selectedFeature)
                && mx >= px && mx <= px + 222
                && my >= py && my <= py + height;
    }
    
    // УПРАВЛЕНИЕ МЕНЮ: обработка кликов, переключателей и выбора функций.
    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int mx = (int) logicalX(click.x());
        int my = (int) logicalY(click.y());
        int button = click.button();

        int x = left();
        int y = top();

        if (waitingForBind) return true;

        // ФУНКЦИЯ МЕНЮ: переключение категорий.
        for (int i = 0; i < categories.length; i++) {
            int cy = y + 58 + i * 36;

            if (mx >= x + 12 && mx <= x + 132
                    && my >= cy - 4 && my <= cy + 26) {
                selectedCategory = i;
                selectedFeature = null;
                scroll = 0;
                return true;
            }
        }

        // ФУНКЦИЯ МЕНЮ: выбор функции из списка.
        List<Feature> features = categoryFeatures();
        int listY = y + 66;
        int rowHeight = 34;

        for (int i = 0; i < features.size(); i++) {
            Feature feature = features.get(i);
            int fy = listY + i * rowHeight - (int) scroll;

            if (mx >= x + 151 && mx <= x + 369
                    && my >= fy - 4 && my <= fy + 26) {
                selectedFeature = feature;

                // ФУНКЦИЯ МЕНЮ: включение или выключение функции.
                if (mx >= x + 330) {
                    feature.toggle();
                    ConfigManager.save();
                }

                return true;
            }
        }

        // ФУНКЦИЯ МЕНЮ: обработка кликов по панели настроек.
        if (insideSettings(mx, my) && selectedFeature != null) {
            if (selectedFeature.name().equals("Client Color")) {
                selectedFeature.nextMode();
                ConfigManager.save();
                return true;
            }

            if (selectedFeature.name().equals("View Model")) {
                return true;
            }
        }

        return super.mouseClicked(click, doubled);
    }

    // УПРАВЛЕНИЕ МЕНЮ: обработка прокрутки списка функций.
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int x = left();
        int y = top();

        if (mouseX >= x + 145 && mouseX <= x + 375
                && mouseY >= y + 54 && mouseY <= y + WH - 12) {
            scroll -= verticalAmount * 20;

            if (scroll < 0) scroll = 0;

            return true;
        }

        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    // УПРАВЛЕНИЕ БИНДАМИ: назначение клавиши функции.
    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.key();

        if (waitingForBind && selectedFeature != null) {
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                waitingForBind = false;
                return true;
            }

            selectedFeature.setKey(key);
            waitingForBind = false;
            ConfigManager.save();
            return true;
        }

        // ФУНКЦИЯ CONFIG: ручное сохранение клавишей S.
        if (key == GLFW.GLFW_KEY_S) {
            ConfigManager.save();
            return true;
        }

        return super.keyPressed(input);
    }

    // ФУНКЦИЯ МЕНЮ: игра не ставится на паузу при открытии PulseFX.
    @Override
    public boolean shouldPause() {
        return false;
    }
}
