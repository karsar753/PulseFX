package dev.pulsefx.render;

import dev.pulsefx.config.ConfigManager;
import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.gps.GpsManager;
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
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class RenderWindows {

    private static final Panel TARGET = new Panel(215, 12, 150, 54);
    private static final Panel COOLDOWN = new Panel(215, 78, 190, 160);
    private static final Panel POTIONS = new Panel(215, 250, 190, 100);
    private static final Panel ARMOR = new Panel(215, 370, 164, 58);
    private static final Panel GPS = new Panel(420, 12, 190, 78);

    private static final int CORNER_RADIUS = 7;
    private static final int RESIZE_SIZE = 12;

    private static boolean mouseDown;
    private static Panel dragging;
    private static Panel resizing;

    private static double offsetX;
    private static double offsetY;

    private RenderWindows() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(RenderWindows::tick);
        HudRenderCallback.EVENT.register((ctx, tickCounter) -> render(ctx));
    }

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
            Panel[] panels = {GPS, ARMOR, POTIONS, COOLDOWN, TARGET};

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

        if (down && resizing != null) {
            resizing.w = clamp(
                    (int) (x - resizing.x + offsetX),
                    120,
                    mc.getWindow().getScaledWidth() - resizing.x
            );

            resizing.h = clamp(
                    (int) (y - resizing.y + offsetY),
                    55,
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

    private static boolean insideResizeHandle(
            Panel p, double x, double y, int height
    ) {
        return x >= p.x + p.w - RESIZE_SIZE
                && x <= p.x + p.w
                && y >= p.y + height - RESIZE_SIZE
                && y <= p.y + height;
    }

    public static int[] position(String id) {
        Panel p = panel(id);
        return new int[]{p.x, p.y};
    }

    public static void setPosition(String id, int x, int y) {
        Panel p = panel(id);
        p.x = Math.max(0, x);
        p.y = Math.max(0, y);
    }

    private static Panel panel(String id) {
        return switch (id) {
            case "targetInfo" -> TARGET;
            case "itemCooldown" -> COOLDOWN;
            case "potionsList" -> POTIONS;
            case "armorDisplay" -> ARMOR;
            case "gps" -> GPS;
            default -> throw new IllegalArgumentException(
                    "Unknown panel: " + id
            );
        };
    }

    private static boolean enabled(Panel p) {
        String name;

        if (p == GPS) {
            name = "GPS";
        } else if (p == TARGET) {
            name = "Target Info";
        } else if (p == COOLDOWN) {
            name = "Item Cooldown";
        } else if (p == POTIONS) {
            name = "Potions List";
        } else {
            name = "Armor Display";
        }

        return FeatureManager.find(name)
                .map(Feature::enabled)
                .orElse(false);
    }

    private static int currentHeight(Panel p) {
        return p == ARMOR ? 58 : p == GPS ? 78 : p.h;
    }

    private static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player == null || mc.world == null) return;

        if (enabled(TARGET)) renderTarget(ctx, mc);
        if (enabled(COOLDOWN)) renderCooldown(ctx, mc);
        if (enabled(POTIONS)) renderPotions(ctx, mc);
        if (enabled(ARMOR)) renderArmor(ctx, mc);
        if (enabled(GPS)) renderGps(ctx, mc);
    }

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

    private static void renderCooldown(DrawContext ctx, MinecraftClient mc) {
        List<String> lines = new ArrayList<>();
        addInventoryCooldowns(lines, mc);

        if (lines.isEmpty()) {
            lines.add("Нет предметов в инвентаре");
        }

        panel(ctx, mc, COOLDOWN, "Item Cooldown", lines);
    }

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

    private static void renderPotions(DrawContext ctx, MinecraftClient mc) {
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

            lines.add(type.getName().getString() + ": " + duration);
        }

        int height = Math.max(
                POTIONS.h,
                23 + Math.min(lines.size(), 20) * 11 + 5
        );

        drawPanel(ctx, mc, POTIONS, "Potions List", height);

        int y = POTIONS.y + 23;

        for (int i = 0; i < lines.size() && i < 20; i++) {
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
        private static void renderGps(DrawContext ctx, MinecraftClient mc) {
        BlockPos pos = mc.player.getBlockPos();
        List<String> lines = new ArrayList<>();

        lines.add("X: " + pos.getX() + "   Y: " + pos.getY() + "   Z: " + pos.getZ());

        lines.add("Направление: "
                + GpsManager.facingDirection(mc.player.getYaw()));

        if (GpsManager.hasTarget()) {
            lines.add(String.format(
                    Locale.ROOT,
                    "Метка: %.0f, %.0f, %.0f",
                    GpsManager.targetX(),
                    GpsManager.targetY(),
                    GpsManager.targetZ()
            ));

            lines.add(String.format(
                    Locale.ROOT,
                    "До метки: %.1f блоков • %s",
                    GpsManager.distanceToTarget(),
                    GpsManager.directionToTarget()
            ));
        } else {
            lines.add("Метка не установлена");
            lines.add("/pulsefx gps here — поставить метку");
        }

        panel(ctx, mc, GPS, "GPS", lines);
    }

    private static void renderArmor(DrawContext ctx, MinecraftClient mc) {
        drawPanel(ctx, mc, ARMOR, "Armor Display", ARMOR.h);

        EquipmentSlot[] armorSlots = {
                EquipmentSlot.HEAD,
                EquipmentSlot.CHEST,
                EquipmentSlot.LEGS,
                EquipmentSlot.FEET
        };

        int slotSize = 30;
        int gap = 7;
        int startX = ARMOR.x + 8;
        int itemY = ARMOR.y + 22;

        for (int i = 0; i < armorSlots.length; i++) {
            int x = startX + i * (slotSize + gap);

            ItemStack stack = mc.player.getEquippedStack(armorSlots[i]);

            PulseDraw.roundedRect(
                    ctx,
                    x,
                    itemY,
                    slotSize,
                    slotSize,
                    4,
                    0xFF252530
            );

            if (!stack.isEmpty()) {
                ctx.drawItem(stack, x + 7, itemY + 3);

                if (stack.isDamageable()) {
                    int maxDamage = stack.getMaxDamage();
                    int damage = stack.getDamage();
                    int remaining = Math.max(0, maxDamage - damage);

                    int percent = Math.round(
                            remaining * 100.0f / maxDamage
                    );

                    int barWidth = 24;
                    int filled = Math.round(barWidth * percent / 100.0f);

                    PulseDraw.roundedRect(
                            ctx,
                            x + 3,
                            itemY + 25,
                            barWidth,
                            3,
                            1,
                            0xFF44444D
                    );

                    if (filled > 0) {
                        int color = percent <= 25
                                ? 0xFFFF4444
                                : percent <= 50
                                ? 0xFFFFB347
                                : 0xFF65D66E;

                        PulseDraw.roundedRect(
                                ctx,
                                x + 3,
                                itemY + 25,
                                filled,
                                3,
                                1,
                                color
                        );
                    }

                    if (percent <= 25) {
                        ctx.drawTextWithShadow(
                                mc.textRenderer,
                                Text.literal("!!"),
                                x + 17,
                                itemY - 2,
                                0xFFFF4444
                        );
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

    private static void panel(
            DrawContext ctx,
            MinecraftClient mc,
            Panel p,
            String title,
            List<String> lines
    ) {
        int height = Math.max(
                p.h,
                23 + Math.min(lines.size(), 20) * 12 + 5
        );

        drawPanel(ctx, mc, p, title, height);

        int y = p.y + 23;

        for (int i = 0; i < lines.size() && i < 20; i++) {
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

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(value, max));
    }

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
