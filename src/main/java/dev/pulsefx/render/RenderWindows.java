
package dev.pulsefx.render;

import dev.pulsefx.config.ConfigManager;
import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// ФУНКЦИЯ RENDER WINDOWS: управление перемещаемыми и изменяемыми окнами HUD.
public final class RenderWindows {

    // ФУНКЦИЯ HUD WINDOWS: начальные координаты и размеры окон.
    private static final Panel TARGET = new Panel(215, 12, 150, 54);
    private static final Panel COOLDOWN = new Panel(215, 78, 190, 160);
    private static final Panel POTIONS = new Panel(215, 250, 190, 100);
    private static final Panel ARMOR = new Panel(215, 370, 82, 42);

    // ФУНКЦИЯ DAMAGE INDICATOR: отдельное окно последнего нанесённого урона.
    private static final Panel DAMAGE = new Panel(215, 430, 150, 54);

    private static final int CORNER_RADIUS = 16;
    private static final int RESIZE_SIZE = 12;

    // ФУНКЦИЯ HUD WINDOWS: состояние перетаскивания и изменения размера.
    private static boolean mouseDown;
    private static Panel dragging;
    private static Panel resizing;

    private static double offsetX;
    private static double offsetY;

    private RenderWindows() {}

    // ФУНКЦИЯ HUD WINDOWS: регистрация обновления окон и их отрисовки.
    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(RenderWindows::tick);
        HudRenderCallback.EVENT.register((ctx, tickCounter) -> render(ctx));
    }

    // ФУНКЦИЯ HUD WINDOWS: обработка мыши при открытом игровом чате.
    private static void tick(MinecraftClient mc) {
        if (mc.getWindow() == null
                || !(mc.currentScreen instanceof ChatScreen)) {
            dragging = null;
            resizing = null;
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
            // ФУНКЦИЯ HUD WINDOWS: все окна, доступные для перемещения и изменения размера.
            Panel[] panels = {DAMAGE, ARMOR, POTIONS, COOLDOWN, TARGET};

            for (Panel panel : panels) {
                if (!enabled(panel)) continue;

                int height = currentHeight(panel);

                if (insideResizeHandle(panel, x, y, height)) {
                    resizing = panel;
                    offsetX = panel.x + panel.w - x;
                    offsetY = panel.y + height - y;
                    break;
                }

                if (x >= panel.x && x <= panel.x + panel.w
                        && y >= panel.y && y <= panel.y + height) {
                    dragging = panel;
                    offsetX = x - panel.x;
                    offsetY = y - panel.y;
                    break;
                }
            }
        }

        // ФУНКЦИЯ HUD WINDOWS: перемещение выбранного окна мышью.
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

        // ФУНКЦИЯ HUD WINDOWS: изменение ширины и высоты окна мышью.
        if (down && resizing != null) {
            resizing.w = clamp(
                    (int) (x - resizing.x + offsetX),
                    82,
                    mc.getWindow().getScaledWidth() - resizing.x
            );

            resizing.h = clamp(
                    (int) (y - resizing.y + offsetY),
                    42,
                    mc.getWindow().getScaledHeight() - resizing.y
            );
        }

        if (!down && mouseDown) {
            if (dragging != null || resizing != null) {
                ConfigManager.save();
            }

            dragging = null;
            resizing = null;
        }

        mouseDown = down;
    }

    // ФУНКЦИЯ HUD WINDOWS: проверка нажатия на угол изменения размера.
    private static boolean insideResizeHandle(
            Panel p, double x, double y, int height
    ) {
        return x >= p.x + p.w - RESIZE_SIZE
                && x <= p.x + p.w
                && y >= p.y + height - RESIZE_SIZE
                && y <= p.y + height;
    }

    // ФУНКЦИЯ CONFIG: получение координат окна по его идентификатору.
    public static int[] position(String id) {
        Panel p = panel(id);
        return new int[]{p.x, p.y};
    }

    // ФУНКЦИЯ CONFIG: получение размеров окна по его идентификатору.
    public static int[] size(String id) {
        Panel p = panel(id);
        return new int[]{p.w, p.h};
    }

    // ФУНКЦИЯ CONFIG: установка размеров окна.
    public static void setSize(String id, int width, int height) {
        Panel p = panel(id);
        p.w = clamp(width, 82, 600);
        p.h = clamp(height, 42, 500);
    }

    // ФУНКЦИЯ CONFIG: установка координат окна.
    public static void setPosition(String id, int x, int y) {
        Panel p = panel(id);
        p.x = Math.max(0, x);
        p.y = Math.max(0, y);
    }

    // ФУНКЦИЯ CONFIG: поиск окна по его строковому идентификатору.
    private static Panel panel(String id) {
        return switch (id) {
            case "targetInfo" -> TARGET;
            case "itemCooldown" -> COOLDOWN;
            case "potionsList" -> POTIONS;
            case "armorDisplay" -> ARMOR;

            // ФУНКЦИЯ DAMAGE INDICATOR: идентификатор окна для сохранения настроек.
            case "damageIndicator" -> DAMAGE;

            default -> throw new IllegalArgumentException(
                    "Unknown panel: " + id
            );
        };
    }

    // ФУНКЦИЯ HUD WINDOWS: проверка, включено ли соответствующее окно.
    private static boolean enabled(Panel p) {
        String name;

        if (p == TARGET) {
            name = "Target Info";
        } else if (p == COOLDOWN) {
            name = "Item Cooldown";
        } else if (p == POTIONS) {
            name = "Potions List";
        } else if (p == ARMOR) {
            name = "Armor Display";
        } else {
            name = "Damage Indicator";
        }

        return FeatureManager.find(name)
                .map(Feature::enabled)
                .orElse(false);
    }

    private static int currentHeight(Panel p) {
        return p.h;
    }

    // ФУНКЦИЯ HUD WINDOWS: отрисовка всех включённых окон.
    private static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player == null || mc.world == null) return;

        if (enabled(TARGET)) renderTarget(ctx, mc);
        if (enabled(COOLDOWN)) renderCooldown(ctx, mc);
        if (enabled(POTIONS)) renderPotions(mc, ctx);
        if (enabled(ARMOR)) renderArmor(mc, ctx);

        // ФУНКЦИЯ DAMAGE INDICATOR: отрисовка отдельного окна последнего урона.
        if (enabled(DAMAGE)) renderDamage(ctx, mc);
    }

    // ФУНКЦИЯ TARGET INFO: отображение имени цели и её здоровья.
    private static void renderTarget(DrawContext ctx, MinecraftClient mc) {
        String name = "Нет цели";
        String hp = "HP: —";

        if (mc.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult hit
                && hit.getEntity() instanceof PlayerEntity player
                && player.isAlive()) {
            name = player.getName().getString();

            hp = String.format(
                    Locale.ROOT,
                    "HP: %.1f / %.1f",
                    player.getHealth(),
                    player.getMaxHealth()
            );
        }

        panel(ctx, mc, TARGET, "Target Info", List.of(name, hp));
    }

    // ФУНКЦИЯ ITEM COOLDOWN: отображение оставшегося времени перезарядки предметов.
    private static void renderCooldown(DrawContext ctx, MinecraftClient mc) {
        List<String> lines = new ArrayList<>();
        addInventoryCooldowns(lines, mc);

        if (lines.isEmpty()) {
            lines.add("Нет предметов в инвентаре");
        }

        COOLDOWN.h = clamp(27 + lines.size() * 12, 42, 500);
        panel(ctx, mc, COOLDOWN, "Item Cooldown", lines);
    }

    // ФУНКЦИЯ ITEM COOLDOWN: список предметов, для которых отслеживается перезарядка.
    private static void addInventoryCooldowns(
            List<String> lines,
            MinecraftClient mc
    ) {
        Item[] trackedItems = {
                Items.WIND_CHARGE,
                Items.MACE,
                Items.GOLDEN_APPLE,
                Items.ENCHANTED_GOLDEN_APPLE,
                Items.ENDER_PEARL,
                Items.CHORUS_FRUIT,
                Items.FIREWORK_ROCKET,
                Items.SUGAR,
                Items.ENDER_EYE,
                Items.FIRE_CHARGE,
                Items.PHANTOM_MEMBRANE,
                Items.DRIED_KELP,
                Items.NETHERITE_SCRAP
        };

        for (Item item : trackedItems) {
            for (int slot = 0;
                 slot < mc.player.getInventory().size();
                 slot++) {
                ItemStack stack = mc.player.getInventory().getStack(slot);

                if (stack.isEmpty() || !stack.isOf(item)) continue;

                float cooldown = mc.player.getItemCooldownManager()
                        .getCooldownProgress(stack, 0.0f);

                if (cooldown > 0.0f) {
                    int percent = Math.round(cooldown * 100.0f);
                    lines.add(stack.getName().getString() + ": " + percent + "%");
                }

                break;
            }
        }
    }

    // ФУНКЦИЯ POTIONS LIST: отображение активных эффектов зелий и их длительности.
    private static void renderPotions(MinecraftClient mc, DrawContext ctx) {
        List<String> lines = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();

        for (var effect : mc.player.getStatusEffects()) {
            var type = effect.getEffectType().value();

            boolean positive = type.getCategory()
                    == StatusEffectCategory.BENEFICIAL;

            colors.add(positive ? 0xFF9BFF45 : 0xFFFF5555);

            int seconds = Math.max(0, effect.getDuration() / 20);

            String duration = effect.isInfinite()
                    ? "∞"
                    : String.format(
                            Locale.ROOT,
                            "%d:%02d",
                            seconds / 60,
                            seconds % 60
                    );

            // ФУНКЦИЯ POTIONS LIST: отображение уровня эффекта.
            int level = effect.getAmplifier() + 1;
            String levelText = "ур. " + level;

            lines.add(type.getName().getString() + " " + levelText + ": " + duration);
        }

        POTIONS.h = clamp(27 + Math.max(1, lines.size()) * 11, 42, 500);
        drawPanel(ctx, mc, POTIONS, "Potions List", POTIONS.h);

        int y = POTIONS.y + 23;

        for (int i = 0; i < lines.size(); i++) {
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

    // ФУНКЦИЯ DAMAGE INDICATOR: отображение последнего нанесённого урона.
    private static void renderDamage(DrawContext ctx, MinecraftClient mc) {
        List<String> lines = DamageIndicator.hasDamage()
                ? List.of(String.format(
                        Locale.ROOT,
                        "Урон: %.1f",
                        DamageIndicator.getLastDamage()
                ))
                : List.of();

        panel(ctx, mc, DAMAGE, "Damage Indicator", lines);
    }
    
    // ФУНКЦИЯ ARMOR DISPLAY: отображение экипированной брони и её прочности.
    private static void renderArmor(MinecraftClient mc, DrawContext ctx) {
        drawPanel(ctx, mc, ARMOR, "Armor Display", ARMOR.h);

        EquipmentSlot[] armorSlots = {
                EquipmentSlot.HEAD,
                EquipmentSlot.CHEST,
                EquipmentSlot.LEGS,
                EquipmentSlot.FEET
        };

        int slotSize = 16;
        int gap = 3;
        int columns = Math.max(1, (ARMOR.w - 10) / (slotSize + gap));
        int rows = Math.max(1, (ARMOR.h - 25) / 24);

        for (int i = 0; i < armorSlots.length && i < columns * rows; i++) {
            int col = i % columns;
            int row = i / columns;
            int x = ARMOR.x + 5 + col * (slotSize + gap);
            int itemY = ARMOR.y + 20 + row * 24;
            ItemStack stack = mc.player.getEquippedStack(armorSlots[i]);

            PulseDraw.roundedRect(ctx, x, itemY, slotSize, slotSize, 4, 0xFF252530);

            if (!stack.isEmpty()) {
                ctx.drawItem(stack, x, itemY);

                if (stack.isDamageable()) {
                    int maxDamage = stack.getMaxDamage();
                    int remaining = Math.max(0, maxDamage - stack.getDamage());
                    int percent = Math.round(remaining * 100.0f / maxDamage);
                    int filled = Math.round(slotSize * percent / 100.0f);

                    PulseDraw.roundedRect(ctx, x, itemY + 18, slotSize, 3, 1, 0xFF44444D);

                    if (filled > 0) {
                        int color = percent <= 25 ? 0xFFFF4444
                                : percent <= 50 ? 0xFFFFB347 : 0xFF65D66E;

                        PulseDraw.roundedRect(ctx, x, itemY + 18, filled, 3, 1, color);
                    }
                }
            } else {
                ctx.drawTextWithShadow(
                        mc.textRenderer,
                        Text.literal("-"),
                        x + 12,
                        itemY + 9,
                        0xFF777780
                );
            }
        }
    }

    // ФУНКЦИЯ HUD WINDOWS: общий метод отрисовки окна с заголовком и текстовыми строками.
    private static void panel(
            DrawContext ctx,
            MinecraftClient mc,
            Panel p,
            String title,
            List<String> lines
    ) {
        int height = p.h;
        drawPanel(ctx, mc, p, title, height);

        int y = p.y + 23;
        int visibleLines = Math.max(0, Math.min(20, (height - 27) / 12));

        for (int i = 0; i < lines.size() && i < visibleLines; i++) {
            ctx.drawTextWithShadow(
                    mc.textRenderer,
                    Text.literal(lines.get(i)),
                    p.x + 8,
                    y,
                    0xFFE7E7EA
            );

            y += 12;
        }
    }

    // ФУНКЦИЯ HUD WINDOWS: отрисовка фона, заголовка и декоративных элементов окна.
    private static void drawPanel(
            DrawContext ctx,
            MinecraftClient mc,
            Panel p,
            String title,
            int height
    ) {
        int accent = PulseColors.accent();

        PulseDraw.roundedRect(
                ctx,
                p.x,
                p.y,
                p.w,
                height,
                CORNER_RADIUS,
                0xE5101018
        );

        PulseDraw.roundedRect(
                ctx,
                p.x,
                p.y,
                p.w,
                3,
                2,
                accent
        );

        ctx.drawTextWithShadow(
                mc.textRenderer,
                Text.literal(title),
                p.x + 8,
                p.y + 7,
                accent
        );

        PulseDraw.roundedRect(
                ctx,
                p.x + p.w - 10,
                p.y + height - 4,
                6,
                2,
                1,
                accent
        );

        PulseDraw.roundedRect(
                ctx,
                p.x + p.w - 6,
                p.y + height - 8,
                2,
                6,
                1,
                accent
        );
    }

    // ФУНКЦИЯ HUD WINDOWS: ограничение значения заданными минимумом и максимумом.
    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(value, max));
    }

    // ФУНКЦИЯ HUD WINDOWS: хранение координат и размеров отдельного окна.
    private static final class Panel {
        int x;
        int y;
        int w;
        int h;

        Panel(int x, int y, int w, int h) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
        }
    }
}
