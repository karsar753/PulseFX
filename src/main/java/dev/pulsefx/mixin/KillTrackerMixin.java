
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

// ФУНКЦИЯ KILL TRACKER:
// Отслеживание убийств игроков в радиусе 50 блоков.
@Mixin(ClientPlayNetworkHandler.class)
public abstract class KillTrackerMixin {

    // ФУНКЦИЯ KILL TRACKER:
    // Максимальное время хранения информации об атакующем — 2 секунды.
    @Unique
    private static final long pulsefx$ATTACKER_TIMEOUT = 2_000L;

    // ФУНКЦИЯ KILL TRACKER:
    // Данные последнего известного атакующего.
    @Unique
    private static final class pulsefx$AttackerInfo {
        private final int entityId;
        private final String playerName;
        private final long timestamp;

        private pulsefx$AttackerInfo(
                int entityId,
                String playerName,
                long timestamp
        ) {
            this.entityId = entityId;
            this.playerName = playerName;
            this.timestamp = timestamp;
        }
    }

    // ФУНКЦИЯ KILL TRACKER:
    // Хранит данные атакующих для каждой получившей урон цели.
    @Unique
    private final Map<Integer, pulsefx$AttackerInfo> pulsefx$lastAttackers =
            new HashMap<>();

    // ФУНКЦИЯ KILL TRACKER:
    // Запоминает игрока, нанёсшего урон, и удаляет старую запись,
    // если новый источник урона не является игроком.
    @Inject(method = "onEntityDamage", at = @At("HEAD"))
    private void pulsefx$trackDamage(
            EntityDamageS2CPacket packet,
            CallbackInfo ci
    ) {
        if (!pulsefx$isEnabled()) {
            pulsefx$lastAttackers.clear();
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.world == null) {
            return;
        }

        int victimId = packet.entityId();
        int attackerId = packet.sourceCauseId();

        // ФУНКЦИЯ KILL TRACKER:
        // Проверяет прямой источник атаки, если основной не определён.
        if (attackerId < 0) {
            attackerId = packet.sourceDirectId();
        }

        // ФУНКЦИЯ KILL TRACKER:
        // Удаляет прежнего атакующего, если источник урона некорректен.
        if (attackerId < 0 || attackerId == victimId) {
            pulsefx$lastAttackers.remove(victimId);
            return;
        }

        Entity attacker = client.world.getEntityById(attackerId);

        // ФУНКЦИЯ KILL TRACKER:
        // Не приписывает убийство игроку, если новый источник урона —
        // моб, окружение или другая сущность.
        if (!(attacker instanceof PlayerEntity playerAttacker)) {
            pulsefx$lastAttackers.remove(victimId);
            return;
        }

        // ФУНКЦИЯ KILL TRACKER:
        // Сохраняет ID, ник и время последней атаки игрока.
        pulsefx$lastAttackers.put(
                victimId,
                new pulsefx$AttackerInfo(
                        attackerId,
                        playerAttacker.getName().getString(),
                        System.currentTimeMillis()
                )
        );
    }

    // ФУНКЦИЯ KILL TRACKER:
    // Проверяет пакет смерти игрока.
    @Inject(method = "onEntityStatus", at = @At("HEAD"))
    private void pulsefx$trackDeath(
            EntityStatusS2CPacket packet,
            CallbackInfo ci
    ) {
        if (!pulsefx$isEnabled()) {
            pulsefx$lastAttackers.clear();
            return;
        }

        if (packet.getStatus() != 3) {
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
        // Проверяет расстояние до погибшего игрока.
        if (client.player.squaredDistanceTo(victim) > 50.0 * 50.0) {
            pulsefx$lastAttackers.remove(victim.getId());
            return;
        }

        // ФУНКЦИЯ KILL TRACKER:
        // Получает и удаляет сохранённые данные атакующего.
        pulsefx$AttackerInfo attackerInfo =
                pulsefx$lastAttackers.remove(victim.getId());

        if (attackerInfo == null) {
            return;
        }

        // ФУНКЦИЯ KILL TRACKER:
        // Не использует устаревшие данные об атакующем.
        if (System.currentTimeMillis() - attackerInfo.timestamp
                > pulsefx$ATTACKER_TIMEOUT) {
            return;
        }

        String killerName = attackerInfo.playerName;
        String victimName = victim.getName().getString();

        // ФУНКЦИЯ KILL TRACKER:
        // Проверяет, был ли атакующим локальный игрок.
        boolean localPlayerKilled =
                attackerInfo.entityId == client.player.getId();

        // ФУНКЦИЯ KILL TRACKER:
        // Сообщение, если локальный игрок убил другого игрока.
        if (localPlayerKilled) {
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
