
package dev.pulsefx.mixin;

import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.render.PulseColors;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class TotemTrackerMixin {

    @Inject(
            method = "onEntityStatus",
            at = @At("HEAD")
    )
    private void pulsefx$totemTracker(
            EntityStatusS2CPacket packet,
            CallbackInfo ci
    ) {
        boolean enabled = FeatureManager.find("Totem Tracker")
                .map(feature -> feature.enabled())
                .orElse(false);

        if (!enabled) {
            return;
        }

        if (packet.getStatus() != 35) {
            return;
        }

        MinecraftClient client =
                MinecraftClient.getInstance();

        if (client.player == null || client.world == null) {
            return;
        }

        Entity entity = packet.getEntity(client.world);

        if (!(entity instanceof PlayerEntity target)) {
            return;
        }

        String targetName = target.getName().getString();

        Text prefix = Text.literal("[PFX] ")
                .styled(style -> style.withColor(PulseColors.accent()));

        Text message;

        if (target == client.player) {
            Entity attacker = client.player.getAttacker();

            String attackerName = attacker != null
                    ? attacker.getName().getString()
                    : "Unknown";

            message = prefix.copy()
                    .append(Text.literal("Вам снёс тотем ")
                            .formatted(Formatting.WHITE))
                    .append(Text.literal(attackerName)
                            .formatted(Formatting.GRAY))
                    .append(Text.literal("!")
                            .formatted(Formatting.WHITE));

        } else {
            message = prefix.copy()
                    .append(Text.literal("Вы снесли тотем игроку ")
                            .formatted(Formatting.WHITE))
                    .append(Text.literal(targetName)
                            .formatted(Formatting.GRAY))
                    .append(Text.literal("!")
                            .formatted(Formatting.WHITE));
        }

        client.inGameHud.getChatHud().addMessage(message);
    }
}
