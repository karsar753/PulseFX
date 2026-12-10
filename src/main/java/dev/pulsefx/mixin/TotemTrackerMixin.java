
package dev.pulsefx.mixin;

import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.render.PulseColors;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.text.Text;
import net.minecraft.text.MutableText;
import net.minecraft.util.Formatting;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class TotemTrackerMixin {

    @Unique
    private final Map<Integer, Integer> pulsefx$lastAttackers =
            new HashMap<>();

    @Inject(
            method = "onEntityDamage",
            at = @At("HEAD")
    )
    private void pulsefx$trackDamage(
            EntityDamageS2CPacket packet,
            CallbackInfo ci
    ) {
        if (!pulsefx$isEnabled()) {
            return;
        }

        int victimId = packet.entityId();
        int attackerId = packet.sourceCauseId();

        if (attackerId < 0) {
            attackerId = packet.sourceDirectId();
        }

        if (attackerId >= 0 && attackerId != victimId) {
            pulsefx$lastAttackers.put(victimId, attackerId);
        }
    }

    @Inject(
            method = "onEntityStatus",
            at = @At("HEAD")
    )
    private void pulsefx$totemTracker(
            EntityStatusS2CPacket packet,
            CallbackInfo ci
    ) {
        if (!pulsefx$isEnabled()) {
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

        Integer attackerId =
                pulsefx$lastAttackers.remove(target.getId());

        if (attackerId == null) {
            return;
        }

        Entity attacker =
                client.world.getEntityById(attackerId);

        if (!(attacker instanceof PlayerEntity attackerPlayer)) {
            return;
        }

        String targetName =
                target.getName().getString();

        String attackerName =
                attackerPlayer.getName().getString();

        if (target == client.player) {

            MutableText message = pulsefx$prefix()
                    .append(Text.literal("Вам снёс тотем ")
                            .formatted(Formatting.WHITE))
                    .append(Text.literal(attackerName)
                            .formatted(Formatting.GRAY))
                    .append(Text.literal("!")
                            .formatted(Formatting.WHITE));

            client.inGameHud.getChatHud().addMessage(message);

        } else if (attackerPlayer == client.player) {

            MutableText message = pulsefx$prefix()
                    .append(Text.literal("Вы снесли тотем игроку ")
                            .formatted(Formatting.WHITE))
                    .append(Text.literal(targetName)
                            .formatted(Formatting.GRAY))
                    .append(Text.literal("!")
                            .formatted(Formatting.WHITE));

            client.inGameHud.getChatHud().addMessage(message);
        }
    }

    @Unique
    private boolean pulsefx$isEnabled() {
        return FeatureManager.find("Totem Tracker")
                .map(feature -> feature.enabled())
                .orElse(false);
    }

    @Unique
    private MutableText pulsefx$prefix() {
        return Text.literal("[PFX] ")
                .styled(style -> style.withColor(PulseColors.accent()));
    }
}
