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

public final class PulseScreen extends Screen {
    private static final String[] CATEGORIES = {
            "VISUALS", "HUD", "RENDER", "OPTIMIZATION"
    };

    // Палитра Client Color: идентификатор, подпись и цвет для отображения.
    private static final String[][] CLIENT_COLORS = {
            {"red", "Красный"}, {"blue", "Синий"}, {"yellow", "Жёлтый"},
            {"acid", "Кислотный"}, {"white", "Белый"}, {"black", "Чёрный"},
            {"burgundy", "Бордовый"}, {"orange", "Оранжевый"},
            {"ocean", "Морской"}, {"cyan", "Бирюзовый"},
            {"beige", "Бежевый"}, {"dark_green", "Тёмно-зелёный"},
            {"pink", "Розовый"}, {"brown", "Коричневый"},
            {"lemon", "Лимонный"}, {"purple", "Фиолетовый"},
            {"crystal", "Хрустальный"}, {"neon", "Неоновый"}
    };
    private static final int WW = 780, WH = 420;
    private static final float UI_SCALE = 0.72f;

    // ФУНКЦИЯ МЕНЮ: преобразование координат мыши с учётом масштаба интерфейса.
    private double logicalX(double value) {
        return width / 2.0 + (value - width / 2.0) / UI_SCALE;
    }

    private double logicalY(double value) {
        return height / 2.0 + (value - height / 2.0) / UI_SCALE;
    }

    // ФУНКЦИЯ МЕНЮ: состояние выбранной категории и выбранной функции.
    private String activeCategory = "VISUALS";
    private Feature selected;
    private boolean waitingForBind;
    private int scroll;

    public PulseScreen() {
        super(Text.literal("PulseFX"));
    }

    // ФУНКЦИЯ МЕНЮ: вычисление левого верхнего угла окна.
    private int left() {
        return width / 2 - WW / 2;
    }

    private int top() {
        return height / 2 - WH / 2;
    }

    // ФУНКЦИЯ Client Color: получение текущего акцентного цвета.
    private int accent() {
        return PulseColors.accent();
    }

    // ФУНКЦИЯ МЕНЮ: формирование списка функций выбранной категории.
    private List<Feature> visible() {
        List<Feature> list = new ArrayList<>();

        java.util.Set<String> hidden = java.util.Set.of(
                "aspect ratio", "2 gps", "free lock"
        );
        java.util.Set<String> added = new java.util.HashSet<>();

        for (Feature f : FeatureManager.all()) {
            String key = f.name().toLowerCase(Locale.ROOT);
            if (f.category().equalsIgnoreCase(activeCategory)
                    && !hidden.contains(key)
                    && added.add(key)) {
                list.add(f);
            }
        }

        return list;
    }

    // ФУНКЦИЯ МЕНЮ: отрисовка окна PulseFX, категорий и списка функций.
    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        var matrices = ctx.getMatrices();

        matrices.pushMatrix();
        matrices.translate(width / 2.0f, height / 2.0f);
        matrices.scale(UI_SCALE, UI_SCALE);
        matrices.translate(-width / 2.0f, -height / 2.0f);

        int x = left(), y = top(), a = accent();
        int mouseX = (int) logicalX(mx);
        int mouseY = (int) logicalY(my);

        // Современная тёмная оболочка меню с отдельной боковой панелью.
        ctx.fill(0, 0, width, height, 0xB9000000);
        PulseDraw.rounded(ctx, x, y, WW, WH, 20, 0xF010141C);
        PulseDraw.rounded(ctx, x + 1, y + 1, WW - 2, WH - 2, 19, 0xF010141C);
        ctx.fill(x + 18, y, x + WW - 18, y + 2, a);
        PulseDraw.rounded(ctx, x + 1, y + 2, 126, WH - 3, 18, 0xFF0B0F16);
        ctx.fill(x + 126, y + 18, x + 127, y + WH - 18, 0xFF252B35);

        ctx.drawTextWithShadow(textRenderer, Text.literal("PULSEFX"),
                x + 18, y + 20, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, Text.literal("VISUAL MOD"),
                x + 18, y + 37, 0xFF7F8998);
        PulseDraw.rounded(ctx, x + 16, y + 54, 94, 2, 1, a);

        // Категории оформлены как компактная навигация.
        for (int i = 0; i < CATEGORIES.length; i++) {
            int by = y + 82 + i * 48;
            boolean active = activeCategory.equals(CATEGORIES[i]);
            boolean hover = mouseX >= x + 10 && mouseX <= x + 116
                    && mouseY >= by - 7 && mouseY <= by + 25;

            if (active || hover) {
                PulseDraw.rounded(ctx, x + 10, by - 7, 106, 32, 10,
                        active ? 0xFF222B38 : 0xFF171E28);
            }
            if (active) {
                PulseDraw.rounded(ctx, x + 10, by - 7, 3, 32, 2, a);
                PulseDraw.rounded(ctx, x + 20, by + 7, 5, 5, 3, a);
            }

            ctx.drawTextWithShadow(textRenderer, Text.literal(CATEGORIES[i]),
                    x + 33, by + 4,
                    active ? 0xFFFFFFFF : 0xFF9AA4B2);
        }

        ctx.drawTextWithShadow(textRenderer,
                Text.literal("RIGHT SHIFT  •  CLOSE"),
                x + 13, y + WH - 27, 0xFF687383);

        ctx.drawTextWithShadow(textRenderer,
                Text.literal(activeCategory),
                x + 146, y + 20, 0xFFF3F5F8);
        ctx.drawTextWithShadow(textRenderer,
                Text.literal("Управление визуальными функциями"),
                x + 146, y + 43, 0xFF8994A3);

        PulseDraw.rounded(ctx, x + WW - 122, y + 15, 105, 23, 10, 0xFF1B222D);
        PulseDraw.rounded(ctx, x + WW - 112, y + 24, 5, 5, 3, a);
        ctx.drawTextWithShadow(textRenderer, Text.literal("PULSEFX ACTIVE"),
                x + WW - 101, y + 23, 0xFFB8C1CD);
        ctx.fill(x + 143, y + 62, x + WW - 16, y + 63, 0xFF252C37);

        if (activeCategory.equals("CLIENT COLOR")) {
            drawClientColorPicker(ctx, x + 143, y + 76, a, mouseX, mouseY);
        } else {
            // ФУНКЦИЯ МЕНЮ: отрисовка карточек зарегистрированных функций.
        List<Feature> features = visible();

            int listX = x + 143;
            int listY = y + 76;
            int colW = 190;
            int rowH = 51;
            int rows = 6;

            int maxScroll = Math.max(0, (features.size() + 1) / 2 - rows);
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

                boolean hover = mouseX >= rx && mouseX <= rx + colW
                        && mouseY >= ry && mouseY <= ry + 43;

                PulseDraw.rounded(ctx, rx, ry, colW, 43, 11,
                        selected == f ? 0xFF273241
                                : hover ? 0xFF222B37 : 0xFF191F29);
                if (selected == f) {
                    PulseDraw.rounded(ctx, rx, ry + 7, 3, 29, 2, a);
                    ctx.fill(rx + 8, ry + 42, rx + colW - 8, ry + 43, 0xFF354252);
                } else {
                    ctx.fill(rx + 10, ry + 42, rx + colW - 10, ry + 43, 0xFF252C36);
                }

                ctx.drawTextWithShadow(textRenderer,
                        Text.literal(f.name()),
                        rx + 10, ry + 8, 0xFFF2F4F7);

                String desc = f.description();

                if (desc.length() > 25) {
                    desc = desc.substring(0, 22) + "...";
                }

                ctx.drawTextWithShadow(textRenderer,
                        Text.literal(desc),
                        rx + 10, ry + 25, 0xFF8994A3);

                // ФУНКЦИЯ МЕНЮ: переключатель включения/выключения функции.
                int sx = rx + colW - 42;
                int sy = ry + 12;

                PulseDraw.rounded(ctx, sx, sy, 30, 16, 9,
                        f.enabled() ? a : 0xFF3B4552);
                PulseDraw.rounded(ctx, sx + (f.enabled() ? 17 : 2), sy + 2,
                        11, 12, 6, 0xFFF5F7FA);
            }

            if (features.isEmpty()) {
                ctx.drawTextWithShadow(textRenderer,
                        Text.literal("В этом разделе пока нет функций"),
                        listX + 10, listY + 12, 0xFFAAAAAA);
            }

            // ФУНКЦИЯ МЕНЮ: открытие панели настроек выбранной функции.
            if (selected != null
                    && selected.category().equalsIgnoreCase(activeCategory)) {

                if (selected.name().equals("Friends")) {
                    drawFriends(ctx, x + 545, y + 76, a);
                } else if (selected.name().equals("HUD")) {
                    drawHudSettings(ctx, x + 545, y + 76, a, selected);
                } else if (hasSettingsPanel(selected)) {
                    drawSettings(ctx, x + 545, y + 76, selected, a);
                }
            }

        }

        // ФУНКЦИЯ БИНДОВ: подсказка при назначении клавиши.
        if (waitingForBind) {
            ctx.fill(x + 140, y + WH - 38,
                    x + WW - 12, y + WH - 12, 0xFF202936);

            ctx.drawTextWithShadow(textRenderer,
                    Text.literal("НАЖМИ КЛАВИШУ ДЛЯ БИНДА — ESC ОТМЕНА"),
                    x + 151, y + WH - 29, 0xFFFFFF55);
        }

        matrices.popMatrix();
        super.render(ctx, mx, my, delta);
    }

    // CLIENT COLOR: отдельный раздел выбора акцентного цвета интерфейса.
    private void drawClientColorPicker(DrawContext ctx, int px, int py,
                                       int accent, int mouseX, int mouseY) {
        Feature colorFeature = FeatureManager.find("Client Color").orElse(null);
        String current = colorFeature == null ? "red" : colorFeature.mode();

        ctx.drawTextWithShadow(textRenderer,
                Text.literal("ВЫБЕРИ ЦВЕТ КЛИЕНТА"),
                px + 8, py + 4, 0xFFF2F4F7);
        ctx.drawTextWithShadow(textRenderer,
                Text.literal("Нажми на цвет, чтобы применить его ко всему интерфейсу PulseFX"),
                px + 8, py + 23, 0xFF8994A3);

        int cellW = 145;
        int cellH = 43;
        int gapX = 8;
        int gapY = 7;
        for (int i = 0; i < CLIENT_COLORS.length; i++) {
            int col = i % 4;
            int row = i / 4;
            int cx = px + col * (cellW + gapX);
            int cy = py + 55 + row * (cellH + gapY);
            String id = CLIENT_COLORS[i][0];
            boolean active = id.equalsIgnoreCase(current);
            boolean hover = mouseX >= cx && mouseX <= cx + cellW
                    && mouseY >= cy && mouseY <= cy + cellH;

            int color = colorForMode(id);
            PulseDraw.rounded(ctx, cx, cy, cellW, cellH, 10,
                    active ? 0xFF273241 : hover ? 0xFF222B37 : 0xFF191F29);
            PulseDraw.rounded(ctx, cx + 8, cy + 8, 27, 27, 7, color);
            ctx.drawTextWithShadow(textRenderer,
                    Text.literal(CLIENT_COLORS[i][1]),
                    cx + 42, cy + 8, 0xFFF2F4F7);
            ctx.drawTextWithShadow(textRenderer,
                    Text.literal(active ? "ВЫБРАН" : "Выбрать"),
                    cx + 42, cy + 23, active ? accent : 0xFF8994A3);
            if (active) {
                PulseDraw.rounded(ctx, cx, cy, cellW, 2, 1, accent);
            }
        }
    }

    // Получает точный цвет из общей палитры PulseColors.
    private int colorForMode(String mode) {
        Feature feature = FeatureManager.find("Client Color").orElse(null);
        if (feature == null) return 0xFFE53945;
        String previous = feature.mode();
        feature.setMode(mode);
        int color = PulseColors.accent();
        feature.setMode(previous);
        return color;
    }

    // ФУНКЦИЯ HUD: отрисовка переключателей отображаемых строк.
    private void drawHudSettings(DrawContext ctx, int px, int py,
                                 int a, Feature f) {
        PulseDraw.rounded(ctx, px, py, 222, 300, 18, 0xFF131922);
        ctx.fill(px, py, px + 222, py + 2, a);
        ctx.fill(px + 10, py + 49, px + 212, py + 50, 0xFF2A3441);

        ctx.drawTextWithShadow(textRenderer,
                Text.literal("HUD НАСТРОЙКИ"),
                px + 12, py + 12, a);

        ctx.drawTextWithShadow(textRenderer,
                Text.literal("Видимые строки"),
                px + 12, py + 32, 0xFFCCCCD2);

        String[] labels = {"Ник", "Пинг", "FPS", "MSK", "XYZ"};
        boolean[] values = {
                f.showName(),
                f.showPing(),
                f.showFps(),
                f.showMsk(),
                f.showXyz()
        };

        // ФУНКЦИЯ HUD: отображение переключателей отдельных строк.
        for (int i = 0; i < labels.length; i++) {
            int yy = py + 58 + i * 35;

            PulseDraw.rounded(ctx, px + 10, yy, 202, 27, 13, 0xFF202936);

            ctx.drawTextWithShadow(textRenderer,
                    Text.literal(labels[i]),
                    px + 18, yy + 9, 0xFFFFFFFF);

            ctx.fill(px + 174, yy + 6,
                    px + 200, yy + 21,
                    values[i] ? a : 0xFF3B4552);
            PulseDraw.rounded(ctx,
                    px + (values[i] ? 188 : 176), yy + 8,
                    10, 11, 5, 0xFFFFFFFF);
        }
    }

    // ФУНКЦИЯ FRIENDS: отрисовка панели друзей.
    private void drawFriends(DrawContext ctx, int px, int py, int a) {
        PulseDraw.rounded(ctx, px, py, 222, 300, 18, 0xFF131922);
        ctx.fill(px, py, px + 222, py + 2, a);
        ctx.drawTextWithShadow(textRenderer,
                Text.literal("FRIENDS"), px + 12, py + 12, a);
        ctx.drawTextWithShadow(textRenderer,
                Text.literal("Управление списком друзей"),
                px + 12, py + 32, 0xFF8994A3);
        ctx.drawTextWithShadow(textRenderer,
                Text.literal("Используй команды:"), px + 12, py + 70, 0xFFE0E0E5);
        ctx.drawTextWithShadow(textRenderer,
                Text.literal("/pulsefx friend add ник"), px + 12, py + 95, 0xFFB8C1CD);
        ctx.drawTextWithShadow(textRenderer,
                Text.literal("/pulsefx friend remove ник"), px + 12, py + 115, 0xFFB8C1CD);
        ctx.drawTextWithShadow(textRenderer,
                Text.literal("/pulsefx friend list"), px + 12, py + 135, 0xFFB8C1CD);
    }

    // ФУНКЦИЯ МЕНЮ: проверка, нужна ли функции отдельная панель настроек.
    private boolean hasSettingsPanel(Feature f) {
        return !java.util.Set.of(
                "No Fire", "Target Info", "Item Cooldown", "Potions List",
                "Armor Display", "Hit Color", "Totem Tracker", "Kill Tracker", "Fast EXP", "Zoom",
                "Item Physics",
                "Particle Optimizer", "Entity Optimizer", "Weather Optimizer",
                "Animation Optimizer", "Smart Optimizer", "Chunk Optimizer",
                "FPS Optimizer", "Extreme FPS"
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
                case "ocean" -> "Морской";
                case "cyan" -> "Бирюзовый";
                case "beige" -> "Бежевый";
                case "dark_green" -> "Тёмно-зелёный";
                case "pink" -> "Розовый";
                case "brown" -> "Коричневый";
                case "lemon" -> "Лимонный";
                case "purple" -> "Фиолетовый";
                case "crystal" -> "Хрустальный";
                case "neon" -> "Неоновый";
                default -> "Красный";
            };
        }
        return f.mode();
    }

    // ФУНКЦИЯ Client Color: переход к следующему цвету темы.
    private String nextClientColor(String current) {
        return switch (current.toLowerCase(Locale.ROOT)) {
            case "red" -> "blue";
            case "blue" -> "yellow";
            case "yellow" -> "acid";
            case "acid" -> "white";
            case "white" -> "black";
            case "black" -> "burgundy";
            case "burgundy" -> "orange";
            case "orange" -> "ocean";
            case "ocean" -> "cyan";
            case "cyan" -> "beige";
            case "beige" -> "dark_green";
            case "dark_green" -> "pink";
            case "pink" -> "brown";
            case "brown" -> "lemon";
            case "lemon" -> "purple";
            case "purple" -> "crystal";
            case "crystal" -> "neon";
            default -> "red";
        };
    }

    // НАСТРОЙКИ ФУНКЦИЙ: вертикальные позиции ползунков в панели.
    private int[] settingOffsets(Feature f) {
        return switch (f.name()) {
                                    case "Target ESP" -> new int[]{78, 172};
            case "Auto Clicker" -> new int[]{125};
            case "View Model" -> new int[]{
                    54, 84, 114, 144, 174,
                    204, 234, 264, 294, 324
            };
            case "No Fire", "Target Info", "Item Cooldown", "Potions List",
                    "Armor Display", "Hit Color", "Totem Tracker", "Kill Tracker", "Fast EXP", "Zoom",
                    "Particle Optimizer", "Entity Optimizer", "Weather Optimizer",
                    "Animation Optimizer", "Smart Optimizer", "Chunk Optimizer",
                    "FPS Optimizer", "Extreme FPS"
                    -> new int[0];
            default -> new int[]{78, 125, 172};
        };
    }

    // НАСТРОЙКИ ФУНКЦИЙ: подписи параметров каждой функции.
    private String[] settingLabels(Feature f) {
        return switch (f.name()) {
            case "Target ESP" -> new String[]{"Расстояние", "Призраки"};
            case "Auto Clicker" -> new String[]{"Интервал (тики)"};
            case "View Model" -> new String[]{
                    "Левая рука — масштаб",
                    "Левая рука — X",
                    "Левая рука — Y",
                    "Левая рука — Z",
                    "Левая рука — поворот",
                    "Правая рука — масштаб",
                    "Правая рука — X",
                    "Правая рука — Y",
                    "Правая рука — Z",
                    "Правая рука — поворот"
            };
            case "Attack Particle" -> new String[]{"Разброс", "Скорость частиц", "Кол-во частиц"};
            case "World Particle" -> new String[]{"Расстояние", "Скорость появления", "Кол-во частиц"};
            case "Jump Circle" -> new String[]{"Размер круга", "Скорость частиц", "Время жизни (сек)"};
            case "China Hat" -> new String[]{"Размер", "Высота", "Кол-во частиц"};
            default -> new String[]{"Размер", "Скорость", "Количество"};
        };
}
    // НАСТРОЙКИ ФУНКЦИЙ: отрисовка панели режимов и ползунков.
    private void drawSettings(DrawContext ctx, int px, int py,
                              Feature f, int a) {
        int panelHeight = f.name().equals("View Model") ? 400 : 340;
        PulseDraw.rounded(ctx, px, py, 222, panelHeight, 18, 0xFF131922);
        ctx.fill(px, py, px + 222, py + 2, a);
        ctx.fill(px + 10, py + 57, px + 212, py + 58, 0xFF2A3441);

        ctx.drawTextWithShadow(textRenderer, Text.literal("НАСТРОЙКИ"),
                px + 12, py + 12, a);
        ctx.drawTextWithShadow(textRenderer, Text.literal(f.name()),
                px + 12, py + 30, 0xFFFFFFFF);

        // ФУНКЦИЯ Client Color: отображение текущей цветовой темы.
        if (f.name().equals("Client Color")) {
            ctx.drawTextWithShadow(textRenderer,
                    Text.literal("Цвет клиента: " + modeLabel(f) + "  [клик]"),
                    px + 12, py + 82, 0xFFE0E0E5);
            ctx.drawTextWithShadow(textRenderer,
                    Text.literal("Выбери цвет оформления PulseFX"),
                    px + 12, py + 105, 0xFF8994A3);
            return;
        }

        int[] offsets = settingOffsets(f);
        String[] labels = settingLabels(f);

        // ФУНКЦИЯ МЕНЮ: отображение режима функции.
        if (!f.modes().isEmpty()) {
            ctx.drawTextWithShadow(textRenderer,
                    Text.literal("Режим: " + f.mode()),
                    px + 12, py + 70, 0xFFE0E0E5);
            ctx.drawTextWithShadow(textRenderer,
                    Text.literal("[Клик — следующий режим]"),
                    px + 12, py + 86, 0xFF8994A3);
        }

        // ФУНКЦИЯ МЕНЮ: отрисовка ползунков настроек.
        for (int i = 0; i < offsets.length; i++) {
            int yy = py + offsets[i];
            int value = f.setting(i);

            ctx.drawTextWithShadow(textRenderer,
                    Text.literal(labels[Math.min(i, labels.length - 1)]),
                    px + 12, yy, 0xFFE0E0E5);

            PulseDraw.rounded(ctx, px + 12, yy + 16, 198, 5, 3, 0xFF343E4B);

            int min = f.minSetting(i);
            int max = f.maxSetting(i);
            float progress = max == min ? 0 : (float) (value - min) / (max - min);
            progress = Math.max(0, Math.min(1, progress));

            PulseDraw.rounded(ctx, px + 12, yy + 16,
                    (int) (198 * progress), 5, 3, a);
            PulseDraw.rounded(ctx,
                    px + 8 + (int) (198 * progress), yy + 12,
                    13, 13, 7, 0xFFFFFFFF);

            ctx.drawTextWithShadow(textRenderer,
                    Text.literal(String.valueOf(value)),
                    px + 178, yy, 0xFFB8C1CD);
        }

        // ФУНКЦИЯ БИНДОВ: отображение назначенной клавиши.
        String bind = f.keyCode() == 0 ? "Не назначена" : GLFW.glfwGetKeyName(f.keyCode(), 0);
        if (bind == null) bind = "Key " + f.keyCode();

        ctx.drawTextWithShadow(textRenderer,
                Text.literal("Клавиша: " + bind),
                px + 12, py + panelHeight - 45, 0xFFB8C1CD);
        ctx.drawTextWithShadow(textRenderer,
                Text.literal("[Нажми для изменения бинда]"),
                px + 12, py + panelHeight - 28, 0xFF8994A3);
    }

    // ФУНКЦИЯ МЕНЮ: обработка кликов мыши.
    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = logicalX(click.x());
        double my = logicalY(click.y());

        int x = left(), y = top();

        // ФУНКЦИЯ МЕНЮ: выбор категории.
        for (int i = 0; i < CATEGORIES.length; i++) {
            int by = y + 82 + i * 48;

            if (mx >= x + 10 && mx <= x + 116
                    && my >= by - 7 && my <= by + 25) {
                activeCategory = CATEGORIES[i];
                selected = null;
                scroll = 0;
                return true;
            }
        }

        // CLIENT COLOR: выбор цветовой темы.
        if (activeCategory.equals("CLIENT COLOR")) {
            Feature colorFeature = FeatureManager.find("Client Color").orElse(null);
            if (colorFeature != null) {
                int px = x + 143;
                int py = y + 76;
                int cellW = 145;
                int cellH = 43;
                int gapX = 8;
                int gapY = 7;

                for (int i = 0; i < CLIENT_COLORS.length; i++) {
                    int col = i % 4;
                    int row = i / 4;
                    int cx = px + col * (cellW + gapX);
                    int cy = py + 55 + row * (cellH + gapY);

                    if (mx >= cx && mx <= cx + cellW
                            && my >= cy && my <= cy + cellH) {
                        colorFeature.setMode(CLIENT_COLORS[i][0]);
                        ConfigManager.save();
                        return true;
                    }
                }
            }
        }

        // ФУНКЦИЯ МЕНЮ: обработка клика по карточкам функций.
        List<Feature> features = visible();
        int listX = x + 143;
        int listY = y + 76;
        int colW = 190;
        int rowH = 51;
        int rows = 6;

        int maxScroll = Math.max(0, (features.size() + 1) / 2 - rows);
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

            if (mx >= rx && mx <= rx + colW
                    && my >= ry && my <= ry + 43) {

                // ФУНКЦИЯ МЕНЮ: переключение состояния функции.
                if (mx >= rx + colW - 48) {
                    f.toggle();
                    ConfigManager.save();
                    return true;
                }

                selected = f;
                return true;
            }
        }

        // ФУНКЦИЯ HUD: переключение отображаемых строк.
        if (selected != null && selected.name().equals("HUD")) {
            int px = x + 545;
            int py = y + 76;

            for (int i = 0; i < 5; i++) {
                int yy = py + 58 + i * 35;

                if (mx >= px + 10 && mx <= px + 212
                        && my >= yy && my <= yy + 27) {
                    switch (i) {
                        case 0 -> selected.setShowName(!selected.showName());
                        case 1 -> selected.setShowPing(!selected.showPing());
                        case 2 -> selected.setShowFps(!selected.showFps());
                        case 3 -> selected.setShowMsk(!selected.showMsk());
                        case 4 -> selected.setShowXyz(!selected.showXyz());
                    }
                    ConfigManager.save();
                    return true;
                }
            }
        }

        // ФУНКЦИЯ МЕНЮ: обработка настроек выбранной функции.
        if (selected != null
                && selected.category().equalsIgnoreCase(activeCategory)) {

            int px = x + 545;
            int py = y + 76;
            int panelHeight = selected.name().equals("View Model") ? 400 : 340;

            if (selected.name().equals("Client Color")
                    && mx >= px && mx <= px + 222
                    && my >= py + 65 && my <= py + 120) {
                selected.setMode(nextClientColor(selected.mode()));
                ConfigManager.save();
                return true;
            }

            if (!selected.modes().isEmpty()
                    && mx >= px && mx <= px + 222
                    && my >= py + 65 && my <= py + 105) {
                List<String> modes = selected.modes();
                int index = modes.indexOf(selected.mode());
                selected.setMode(modes.get((index + 1) % modes.size()));
                ConfigManager.save();
                return true;
            }

            // ФУНКЦИЯ МЕНЮ: изменение значения ползунка.
            int[] offsets = settingOffsets(selected);
            for (int i = 0; i < offsets.length; i++) {
                int yy = py + offsets[i];

                if (mx >= px + 8 && mx <= px + 214
                        && my >= yy + 8 && my <= yy + 30) {

                    int min = selected.minSetting(i);
                    int max = selected.maxSetting(i);
                    double progress = (mx - (px + 12)) / 198.0;
                    progress = Math.max(0, Math.min(1, progress));

                    int value = min + (int) Math.round(progress * (max - min));
                    selected.setSetting(i, value);
                    ConfigManager.save();
                    return true;
                }
            }

            // ФУНКЦИЯ БИНДОВ: включение режима ожидания клавиши.
            if (mx >= px && mx <= px + 222
                    && my >= py + panelHeight - 55
                    && my <= py + panelHeight - 10) {
                waitingForBind = true;
                return true;
            }
        }

        return super.mouseClicked(click, doubled);
    }

    // ФУНКЦИЯ МЕНЮ: обработка прокрутки списка функций.
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY,
                                 double horizontalAmount, double verticalAmount) {
        if (mouseX >= left() + 143 && mouseX <= left() + WW - 10) {
            List<Feature> features = visible();
            int maxScroll = Math.max(0, (features.size() + 1) / 2 - 6);
            scroll -= (int) Math.signum(verticalAmount);
            scroll = Math.max(0, Math.min(maxScroll, scroll));
            return true;
        }

        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    // БИНДЫ: назначение клавиш функциям и сохранение настроек.
    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.key();

        if (waitingForBind && selected != null) {
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                selected.setKeyCode(0);
            } else {
                selected.setKeyCode(key);
            }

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
