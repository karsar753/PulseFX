
package dev.pulsefx.mixin;

import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.render.PulseColors;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;

// ФУНКЦИЯ KILL TRACKER: отслеживание убийств игроков в радиусе 50 блоков.
@Mixin(ClientPlayNetworkHandler.class)
public abstract class KillTrackerMixin {

    // ФУНКЦИЯ KILL TRACKER:
    // Хранит ID последних атакующих для каждого игрока.
    @Unique
    private final Map<Integer, Integer> pulsefx$lastAttackers =
            new HashMap<>();

    // ФУНКЦИЯ KILL TRACKER:
    // Запоминает атакующего по пакету получения урона.
    @Inject(method = "onEntityDamage", at = @At("HEAD"))
    private void pulsefx$trackDamage(
            EntityDamageS2CPacket packet,
            CallbackInfo ci
    ) {
        if (!pulsefx$isEnabled()) {
            return;
        }

        int victimId = packet.entityId();
        int attackerId = packet.sourceCauseId();

        // ФУНКЦИЯ KILL TRACKER:
        // Проверяет прямой источник атаки, если основной не определён.
        if (attackerId < 0) {
            attackerId = packet.sourceDirectId();
        }

        if (attackerId >= 0 && attackerId != victimId) {
            pulsefx$lastAttackers.put(victimId, attackerId);
        }
    }

    // ФУНКЦИЯ KILL TRACKER:
    // Проверяет пакет смерти игрока.
    @Inject(method = "onEntityStatus", at = @At("HEAD"))
    private void pulsefx$trackDeath(
            EntityStatusS2CPacket packet,
            CallbackInfo ci
    ) {
        if (!pulsefx$isEnabled() || packet.getStatus() != 3) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null) {
            return;
        }

        Entity entity = packet.getEntity(client.world);

        if (!(entity instanceof PlayerEntity victim)) {
            return;
        }

        // ФУНКЦИЯ KILL TRACKER:
        // Проверяет расстояние от локального игрока до погибшего.
        if (client.player.squaredDistanceTo(victim) > 50.0 * 50.0) {
            pulsefx$lastAttackers.remove(victim.getId());
            return;
        }

        // ФУНКЦИЯ KILL TRACKER:
        // Получает ID последнего известного атакующего.
        Integer attackerId =
                pulsefx$lastAttackers.remove(victim.getId());

        if (attackerId == null) {
            return;
        }

        Entity attacker = client.world.getEntityById(attackerId);

        if (!(attacker instanceof PlayerEntity killer)) {
            return;
        }

        String victimName = victim.getName().getString();
        String killerName = killer.getName().getString();

        // ФУНКЦИЯ KILL TRACKER:
        // Сообщение, если локальный игрок убил другого игрока.
        if (killer == client.player) {
            MutableText message = pulsefx$prefix()
                    .append(Text.literal("» ")
                            .formatted(Formatting.DARK_GRAY))
                    .append(Text.literal("Ты убил игрока ")
                            .formatted(Formatting.WHITE))
                    .append(Text.literal(victimName)
                            .formatted(Formatting.GRAY))
                    .append(Text.literal("!")
                            .formatted(Formatting.GRAY));

            client.inGameHud.getChatHud().addMessage(message);
            return;
        }

        // ФУНКЦИЯ KILL TRACKER:
        // Сообщение об убийстве другого игрока в радиусе.
        MutableText message = pulsefx$prefix()
                .append(Text.literal("» ")
                        .formatted(Formatting.DARK_GRAY))
                .append(Text.literal("Игрок ")
                        .formatted(Formatting.WHITE))
                .append(Text.literal(killerName)
                        .formatted(Formatting.GRAY))
                .append(Text.literal(" убил ")
                        .formatted(Formatting.WHITE))
                .append(Text.literal(victimName)
                        .formatted(Formatting.GRAY))
                .append(Text.literal("!")
                        .formatted(Formatting.GRAY));

        client.inGameHud.getChatHud().addMessage(message);
    }

    // ФУНКЦИЯ KILL TRACKER:
    // Проверяет, включена ли функция.
    @Unique
    private boolean pulsefx$isEnabled() {
        return FeatureManager.find("Kill Tracker")
                .map(feature -> feature.enabled())
                .orElse(false);
    }

    // ФУНКЦИЯ KILL TRACKER:
    // Создаёт префикс PulseFX с цветом из Client Color.
    @Unique
    private MutableText pulsefx$prefix() {
        return Text.literal("PulseFX ")
                .styled(style -> style.withColor(PulseColors.accent()));
    }
}
