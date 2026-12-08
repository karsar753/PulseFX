package dev.pulsefx.hud;

import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.render.VisualEffects;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public final class PulseHud {
    private PulseHud() {}

    public static void register() {
        HudRenderCallback.EVENT.register((DrawContext ctx, net.minecraft.client.render.RenderTickCounter tickCounter) -> {
            Feature hud = FeatureManager.find("HUD").orElse(null);
            if (hud == null || !hud.enabled()) return;
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null) return;

            List<String> lines = new ArrayList<>();
            if (hud.showFps()) lines.add("FPS: " + mc.getCurrentFps());
            if (hud.showName()) lines.add("Nick: " + mc.player.getName().getString());
            if (hud.showPing()) {
                int ping = -1;
                if (mc.getNetworkHandler() != null) {
                    var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                    if (entry != null) ping = entry.getLatency();
                }
                lines.add("Ping: " + (ping < 0 ? "—" : ping + " ms"));
            }
            String target = VisualEffects.activeTarget();
            if (hud.showTarget() && !target.isBlank()) lines.add("Target: " + target);

            int height = 18 + lines.size() * 12;
            ctx.fill(7, 7, 166, 7 + height, 0x990D0D12);
            ctx.fill(7, 7, 166, 9, 0xFFE53945);
            ctx.drawTextWithShadow(mc.textRenderer, Text.literal("PFX"), 13, 12, 0xFFE53945);
            int y = 24;
            for (String line : lines) {
                ctx.drawTextWithShadow(mc.textRenderer, Text.literal(line), 13, y, 0xFFFFFFFF);
                y += 12;
            }
        });
    }
}
