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
    private static final String[] CATEGORIES = {"VISUALS", "HUD", "RENDER", "OPTIMIZATION"};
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
        return f.name().equals("Client Color") || f.name().equals("Item Glow")
                || f.name().equals("Item ESP") || f.name().equals("Trails")
                || f.name().equals("Custom Crosshair");
    }

    // ФУНКЦИЯ Client Color: перевод названия цветовой темы на русский.
    private String modeLabel(Feature f) {
        if (f.name().equals("Item Glow")) {
            return switch (f.mode().toLowerCase(Locale.ROOT)) {
                case "glint" -> "Glow Glint";
                case "neon" -> "Neon Outline";
                default -> "Neon Outline";
            };
        }
        if (f.name().equals("Item ESP")) {
            return switch (f.mode().toLowerCase(Locale.ROOT)) {
                case "box" -> "Рамка";
                case "glow" -> "Свечение";
                case "outline" -> "Контур";
                default -> "Рамка";
            };
        }
        if (f.name().equals("Trails")) {
            return switch (f.mode().toLowerCase(Locale.ROOT)) {
                case "line" -> "Линия";
                case "ribbon" -> "Лента";
                case "particles" -> "Частицы";
                default -> "Частицы";
            };
        }
        if (f.name().equals("Custom Crosshair")) {
            return switch (f.mode().toLowerCase(Locale.ROOT)) {
                case "dot" -> "Точка";
                case "circle" -> "Круг";
                case "cross" -> "Крест";
                case "plus" -> "Плюс";
                default -> "Плюс";
            };
        }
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

    // ФУНКЦИИ Item ESP, Trails и Custom Crosshair: выбор следующего режима.
    private String nextVisualMode(Feature f) {
        String current = f.mode().toLowerCase(Locale.ROOT);
        return switch (f.name()) {
            case "Item ESP" -> switch (current) {
                case "box" -> "glow";
                case "glow" -> "outline";
                default -> "box";
            };
            case "Trails" -> switch (current) {
                case "particles" -> "line";
                case "line" -> "ribbon";
                default -> "particles";
            };
            case "Custom Crosshair" -> switch (current) {
                case "plus" -> "dot";
                case "dot" -> "circle";
                case "circle" -> "cross";
                default -> "plus";
            };
            default -> current;
        };
    }

    // НАСТРОЙКИ ФУНКЦИЙ: вертикальные позиции ползунков в панели.
    private int[] settingOffsets(Feature f) {
        return switch (f.name()) {
            case "Target ESP" -> new int[]{78, 172};
            case "Item ESP" -> new int[]{132, 190};
            case "Trails", "Custom Crosshair" -> new int[]{132, 190, 248};
            case "Auto Clicker" -> new int[]{125};
            case "Item Glow", "Client Color" -> new int[0];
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
            case "Item ESP" -> new String[]{"Размер рамки", "Толщина"};
            case "Trails" -> new String[]{"Длина следа", "Скорость", "Толщина"};
            case "Custom Crosshair" -> new String[]{"Размер", "Толщина", "Промежуток"};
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

        // ФУНКЦИЯ Item Glow: отображение выбора режима свечения.
        if (f.name().equals("Item Glow")) {
            ctx.drawTextWithShadow(textRenderer,
                    Text.literal("Режим: " + modeLabel(f) + "  [клик]"),
                    px + 12, py + 82, 0xFFE0E0E5);
            ctx.drawTextWithShadow(textRenderer,
                    Text.literal("Выбери тип свечения предметов в руках"),
                    px + 12, py + 105, 0xFF8994A3);
            return;
        }

        // ФУНКЦИЯ Client Color: отображение текущей цветовой темы.
        if (f.name().equals("Client Color")) {
            ctx.drawTextWithShadow(textRenderer,
                    Text.literal("Цвет: " + modeLabel(f) + "  [клик]"),
                    px + 12, py + 82, 0xFFE0E0E5);
            ctx.drawTextWithShadow(textRenderer,
                    Text.literal("Нажми, чтобы сменить тему PulseFX"),
                    px + 12, py + 105, 0xFF8994A3);
            return;
        }

        // ФУНКЦИИ Item ESP, Trails и Custom Crosshair: выбор режима.
        if (f.name().equals("Item ESP") || f.name().equals("Trails")
                || f.name().equals("Custom Crosshair")) {
            ctx.drawTextWithShadow(textRenderer,
                    Text.literal("Тип: " + modeLabel(f) + "  [клик]"),
                    px + 12, py + 82, 0xFFE0E0E5);
        }

        String[] labels = settingLabels(f);
        int[] offsets = settingOffsets(f);
        int count = Math.min(labels.length, offsets.length);

        for (int i = 0; i < count; i++) {
            int labelY = py + offsets[i];
            int barY = labelY + 20;
            double value = sliderValue(f, i);
            double[] range = sliderRange(f, i);
            double progress = (value - range[0]) / (range[1] - range[0]);
            progress = Math.max(0.0, Math.min(1.0, progress));

            ctx.drawTextWithShadow(textRenderer,
                    Text.literal(labels[i]), px + 12, labelY, 0xFFE0E0E5);
            ctx.drawTextWithShadow(textRenderer,
                    Text.literal(formatSettingValue(f, i, value)),
                    px + 168, labelY, 0xFF9DA8B7);

            PulseDraw.rounded(ctx, px + 12, barY, 198, 7, 4, 0xFF303A47);
            int fillWidth = (int) Math.round(198 * progress);
            if (fillWidth > 0) {
                PulseDraw.rounded(ctx, px + 12, barY,
                        fillWidth, 7, 4, a);
            }
            PulseDraw.rounded(ctx,
                    px + 7 + (int) Math.round(198 * progress),
                    barY - 3, 10, 13, 5, 0xFFF2F4F7);
        }
    }

    // НАСТРОЙКИ ФУНКЦИЙ: получение значения ползунка.
    private double sliderValue(Feature f, int index) {
        if (f.name().equals("View Model")) {
            boolean left = index < 5;
            return switch (index % 5) {
                case 0 -> f.viewModelScale(left);
                case 1 -> f.viewModelX(left);
                case 2 -> f.viewModelY(left);
                case 3 -> f.viewModelZ(left);
                default -> f.viewModelRotation(left);
            };
        }
        if (f.name().equals("Auto Clicker")) return f.intervalTicks();
        if (f.name().equals("Item ESP")) {
            return index == 0 ? f.size() : f.thickness();
        }
        if (f.name().equals("Trails")) {
            return switch (index) {
                case 0 -> f.amount();
                case 1 -> f.speed();
                default -> f.thickness();
            };
        }
        if (f.name().equals("Custom Crosshair")) {
            return switch (index) {
                case 0 -> f.size();
                case 1 -> f.thickness();
                default -> f.amount();
            };
        }
        return switch (index) {
            case 0 -> f.size();
            case 1 -> f.speed();
            default -> f.amount();
        };
    }

    // НАСТРОЙКИ ФУНКЦИЙ: минимальные и максимальные значения.
    private double[] sliderRange(Feature f, int index) {
        if (f.name().equals("View Model")) {
            return switch (index % 5) {
                case 0 -> new double[]{0.5, 2.0};
                case 1, 2, 3 -> new double[]{-1.0, 1.0};
                default -> new double[]{-180.0, 180.0};
            };
        }
        if (f.name().equals("Auto Clicker")) return new double[]{1, 100};
        if (f.name().equals("Item ESP")) {
            return index == 0 ? new double[]{0.1, 10.0}
                    : new double[]{0.5, 5.0};
        }
        if (f.name().equals("Trails")) {
            return switch (index) {
                case 0 -> new double[]{1, 250};
                case 1 -> new double[]{0.1, 10};
                default -> new double[]{0.5, 5};
            };
        }
        if (f.name().equals("Custom Crosshair")) {
            return switch (index) {
                case 0 -> new double[]{0.1, 10};
                case 1 -> new double[]{0.5, 5};
                default -> new double[]{1, 250};
            };
        }
        if (f.name().equals("Target ESP")) {
            return index == 0 ? new double[]{1, 100}
                    : new double[]{1, 100};
        }
        return switch (index) {
            case 0 -> new double[]{0.1, 10};
            case 1 -> new double[]{0.1, 10};
            default -> new double[]{1, 250};
        };
    }

    // НАСТРОЙКИ ФУНКЦИЙ: форматирование значений.
    private String formatSettingValue(Feature f, int index, double value) {
        if (f.name().equals("Auto Clicker")) {
            return Integer.toString((int) Math.round(value));
        }
        if (f.name().equals("View Model") && index % 5 == 4) {
            return Integer.toString((int) Math.round(value)) + "°";
        }
        return String.format(Locale.ROOT, "%.1f", value);
    }

    // НАСТРОЙКИ ФУНКЦИЙ: изменение значения при перетаскивании ползунка.
    private void updateSlider(double mouseX, double mouseY) {
        if (selected == null || !hasSettingsPanel(selected)) return;

        int px = left() + 545;
        int py = top() + 76;
        int[] offsets = settingOffsets(selected);

        for (int i = 0; i < offsets.length; i++) {
            int barY = py + offsets[i] + 20;
            if (mouseY < barY - 8 || mouseY > barY + 15
                    || mouseX < px + 8 || mouseX > px + 210) {
                continue;
            }

            double[] range = sliderRange(selected, i);
            double progress = (mouseX - (px + 12)) / 198.0;
            progress = Math.max(0.0, Math.min(1.0, progress));
            double value = range[0] + progress * (range[1] - range[0]);

            if (selected.name().equals("View Model")) {
                boolean leftHand = i < 5;
                switch (i % 5) {
                    case 0 -> selected.setViewModelScale(leftHand, value);
                    case 1 -> selected.setViewModelX(leftHand, value);
                    case 2 -> selected.setViewModelY(leftHand, value);
                    case 3 -> selected.setViewModelZ(leftHand, value);
                    default -> selected.setViewModelRotation(leftHand, value);
                }
            } else if (selected.name().equals("Auto Clicker")) {
                selected.setIntervalTicks((int) Math.round(value));
            } else if (selected.name().equals("Item ESP")) {
                if (i == 0) selected.setSize(value);
                else selected.setThickness(value);
            } else if (selected.name().equals("Trails")) {
                if (i == 0) selected.setAmount(value);
                else if (i == 1) selected.setSpeed(value);
                else selected.setThickness(value);
            } else if (selected.name().equals("Custom Crosshair")) {
                if (i == 0) selected.setSize(value);
                else if (i == 1) selected.setThickness(value);
                else selected.setAmount(value);
            } else {
                if (i == 0) selected.setSize(value);
                else if (i == 1) selected.setSpeed(value);
                else selected.setAmount(value);
            }

            ConfigManager.save();
            return;
        }
    }

    // ФУНКЦИЯ МЕНЮ: проверка, находится ли курсор внутри панели настроек.
    private boolean inSettings(int mx, int my) {
        int px = left() + 545;
        int py = top() + 76;
        int height = selected != null
                && selected.name().equals("View Model") ? 400 : 340;

        return selected != null && hasSettingsPanel(selected)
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
        if (button == 0 && mx >= x + 10 && mx <= x + 116) {
            for (int i = 0; i < CATEGORIES.length; i++) {
                int by = y + 82 + i * 48;

                if (my >= by - 7 && my <= by + 25) {
                    activeCategory = CATEGORIES[i];
                    selected = null;
                    scroll = 0;
                    return true;
                }
            }
        }

        List<Feature> features = visible();

        int lx = x + 143;
        int ly = y + 76;
        int cw = 190;
        int rh = 51;
        int rows = 6;

        // ФУНКЦИЯ МЕНЮ: выбор функции или включение её переключателя.
        if (button == 0 && mx >= lx && mx <= lx + cw * 2 + 8) {
            int col = (mx - lx) / (cw + 8);
            int row = (my - ly) / rh;

            if (col >= 0 && col < 2 && row >= 0 && row < rows) {
                int index = scroll * 2 + col * rows + row;

                if (index < features.size()) {
                    Feature f = features.get(index);

                    int rx = lx + col * (cw + 8);
                    int switchX = rx + cw - 42;

                    if (mx >= switchX && mx <= switchX + 34
                            && my >= ly + row * rh
                            && my <= ly + row * rh + 43) {
                        f.toggle();
                        ConfigManager.save();
                    } else {
                        selected = selected == f ? null : f;
                    }

                    return true;
                }
            }
        }

        // ФУНКЦИЯ FRIENDS: переключение онлайн-списка.
        if (button == 0 && selected != null
                && selected.name().equals("Friends")
                && inSettings(mx, my)) {
            int py = y + 76;

            if (my >= py + 25 && my <= py + 52) {
                selected.setOnlineList(!selected.onlineList());
                ConfigManager.save();
            }

            return true;
        }

        // ФУНКЦИЯ HUD: переключение отображаемых строк.
        if (button == 0 && selected != null
                && selected.name().equals("HUD")
                && inSettings(mx, my)) {
            int py = y + 76;

            int row = (my - (py + 58)) / 35;

            if (row >= 0 && row < 5
                    && my >= py + 58 + row * 35
                    && my <= py + 85 + row * 35) {

                switch (row) {
                    case 0 -> selected.setShowName(!selected.showName());
                    case 1 -> selected.setShowPing(!selected.showPing());
                    case 2 -> selected.setShowFps(!selected.showFps());
                    case 3 -> selected.setShowMsk(!selected.showMsk());
                    case 4 -> selected.setShowXyz(!selected.showXyz());
                }

                ConfigManager.save();
                return true;
            }

            return true;
        }

        // НАСТРОЙКИ ФУНКЦИЙ: обработка кликов по ползункам и выбору цвета.
        if (button == 0 && selected != null && inSettings(mx, my)) {
            int px = x + 545;
            int py = y + 76;

            int[] sliderOffsets = settingOffsets(selected);

            for (int off : sliderOffsets) {
                int by = py + off + 24;

                if (my >= by - 7 && my <= by + 10
                        && mx >= px + 8 && mx <= px + 214) {
                    updateSlider(mx, my);
                    return true;
                }
            }

            // ФУНКЦИЯ Item Glow: переключение режима свечения.
            if (selected.name().equals("Item Glow")
                    && my >= py + 65 && my <= py + 145) {
                selected.setMode(selected.mode().equalsIgnoreCase("glint")
                        ? "neon" : "glint");
                ConfigManager.save();
                return true;
            }

            // ФУНКЦИЯ Client Color: переключение цветовой темы.
            if (selected.name().equals("Client Color")
                    && my >= py + 65 && my <= py + 145) {
                selected.setMode(nextClientColor(selected.mode()));
                ConfigManager.save();
                return true;
            }

            // ФУНКЦИИ Item ESP, Trails и Custom Crosshair: смена типа.
            if ((selected.name().equals("Item ESP")
                    || selected.name().equals("Trails")
                    || selected.name().equals("Custom Crosshair"))
                    && my >= py + 65 && my <= py + 125) {
                selected.setMode(nextVisualMode(selected));
                ConfigManager.save();
                return true;
            }

            return true;
        }

        // ФУНКЦИЯ БИНДОВ: открытие назначения клавиши средней кнопкой мыши.
        if (button == 2) {
            int row = (my - (y + 76)) / 51;
            int col = (mx - (x + 143)) / 198;

            int index = scroll * 2 + col * 6 + row;

            if (col >= 0 && col < 2 && row >= 0 && row < 6
                    && index >= 0 && index < features.size()) {
                selected = features.get(index);
                waitingForBind = true;
                return true;
            }
        }

        if (button == 0 && selected != null && !inSettings(mx, my)) {
            selected = null;
        }

        return super.mouseClicked(click, doubled);
    }

    // ФУНКЦИЯ МЕНЮ: изменение ползунка при перетаскивании мышью.
    @Override
    public boolean mouseDragged(Click click,
                                double deltaX, double deltaY) {
        double mx = logicalX(click.x());
        double my = logicalY(click.y());

        if (click.button() == 0 && selected != null) {
            updateSlider(mx, my);
            return true;
        }

        return super.mouseDragged(click, deltaX, deltaY);
    }

    // ФУНКЦИЯ МЕНЮ: прокрутка списка функций.
    @Override
    public boolean mouseScrolled(double mx, double my,
                                 double horizontal, double vertical) {
        int max = Math.max(0, (visible().size() + 1) / 2 - 6);
        scroll = Math.max(0, Math.min(max, scroll + (vertical < 0 ? 1 : -1)));
        return true;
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
