package dev.pulsefx.hud;

import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.render.VisualEffects;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public final class PulseHud {
    private PulseHud() {}

    public static void register() {
        HudRenderCallback.EVENT.register((DrawContext ctx, net.minecraft.client.render.RenderTickCounter tickCounter) -> {
            Feature hud = FeatureManager.find("HUD").orElse(null);
            if (hud == null || !hud.enabled()) return;

            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null) return;

            int ping = -1;
            if (mc.getNetworkHandler() != null) {
                var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                if (entry != null) ping = entry.getLatency();
            }

            String target = VisualEffects.activeTarget();
            if (target == null || target.isBlank()) target = "—";

            String[] lines = {
                    "Ник: " + mc.player.getName().getString(),
                    "Пинг: " + (ping < 0 ? "—" : ping + " ms"),
                    "FPS: " + mc.getCurrentFps(),
                    "",
                    "Таргет: " + target
            };

            int x = 7, y = 7, width = 190;
            int height = 18 + lines.length * 12;
            ctx.fill(x, y, x + width, y + height, 0xD9101013);
            ctx.fill(x, y, x + width, y + 2, 0xFF8F1824);
            ctx.fill(x, y + 2, x + 2, y + height, 0xFF8F1824);

            ctx.drawTextWithShadow(mc.textRenderer, Text.literal("PFX"), x + 8, y + 7, 0xFFFF3B48);
            ctx.drawTextWithShadow(mc.textRenderer, Text.literal("|"), x + 34, y + 7, 0xFFB7B7B7);
            ctx.drawTextWithShadow(mc.textRenderer, Text.literal("karsar753"), x + 43, y + 7, 0xFFB52A35);

            int textY = y + 23;
            for (String line : lines) {
                if (!line.isEmpty()) {
                    ctx.drawTextWithShadow(mc.textRenderer, Text.literal(line), x + 8, textY, 0xFFE6E6E8);
                }
                textY += 12;
            }
        });
    }
}
