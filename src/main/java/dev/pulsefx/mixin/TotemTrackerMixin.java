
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

// TOTEM TRACKER:
// Отслеживание срабатываний тотемов игроков в радиусе 50 блоков.
@Mixin(ClientPlayNetworkHandler.class)
public abstract class TotemTrackerMixin {

    @Unique
    private static final long pulsefx$ATTACKER_TIMEOUT = 2_000L;

    @Unique
    private static final double pulsefx$RADIUS = 50.0;

    // Информация о последнем атакующем.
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

    // Последний известный атакующий для каждой цели.
    @Unique
    private final Map<Integer, pulsefx$AttackerInfo> pulsefx$lastAttackers =
            new HashMap<>();

    // Запоминает игрока, нанёсшего урон.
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

        // Проверка прямого источника атаки.
        if (attackerId < 0) {
            attackerId = packet.sourceDirectId();
        }

        // Удаляем старую запись при некорректном источнике.
        if (attackerId < 0 || attackerId == victimId) {
            pulsefx$lastAttackers.remove(victimId);
            return;
        }

        Entity attacker = client.world.getEntityById(attackerId);

        // Источник урона должен быть игроком.
        if (!(attacker instanceof PlayerEntity playerAttacker)) {
            pulsefx$lastAttackers.remove(victimId);
            return;
        }

        pulsefx$lastAttackers.put(
                victimId,
                new pulsefx$AttackerInfo(
                        attackerId,
                        playerAttacker.getName().getString(),
                        System.currentTimeMillis()
                )
        );
    }

    // Проверяет срабатывание тотема.
    @Inject(method = "onEntityStatus", at = @At("HEAD"))
    private void pulsefx$trackTotem(
            EntityStatusS2CPacket packet,
            CallbackInfo ci
    ) {
        if (!pulsefx$isEnabled()) {
            pulsefx$lastAttackers.clear();
            return;
        }

        // Статус 35 — срабатывание тотема.
        if (packet.getStatus() != 35) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null) {
            return;
        }

        Entity entity = packet.getEntity(client.world);

        if (!(entity instanceof PlayerEntity target)) {
            return;
        }

        // Проверка радиуса 50 блоков.
        if (client.player.squaredDistanceTo(target)
                > pulsefx$RADIUS * pulsefx$RADIUS) {
            pulsefx$lastAttackers.remove(target.getId());
            return;
        }

        // Получаем информацию об атакующем.
        pulsefx$AttackerInfo attackerInfo =
                pulsefx$lastAttackers.remove(target.getId());

        if (attackerInfo == null) {
            return;
        }

        // Не используем устаревшие данные.
        if (System.currentTimeMillis() - attackerInfo.timestamp
                > pulsefx$ATTACKER_TIMEOUT) {
            return;
        }

        String targetName = target.getName().getString();
        String attackerName = attackerInfo.playerName;

        boolean localPlayerIsTarget =
                target.getId() == client.player.getId();

        boolean localPlayerIsAttacker =
                attackerInfo.entityId == client.player.getId();

        // Тотем сработал у локального игрока.
        if (localPlayerIsTarget) {

            MutableText message = pulsefx$prefix()
                    .append(Text.literal("» ")
                            .formatted(Formatting.DARK_GRAY))
                    .append(Text.literal("Вам снёс тотем ")
                            .formatted(Formatting.WHITE))
                    .append(Text.literal(attackerName)
                            .formatted(Formatting.GRAY))
                    .append(Text.literal("!")
                            .formatted(Formatting.WHITE));

            client.inGameHud.getChatHud().addMessage(message);
            return;
        }

        // Локальный игрок снёс тотем другому.
        if (localPlayerIsAttacker) {

            MutableText message = pulsefx$prefix()
                    .append(Text.literal("» ")
                            .formatted(Formatting.DARK_GRAY))
                    .append(Text.literal("Вы снесли тотем игроку ")
                            .formatted(Formatting.WHITE))
                    .append(Text.literal(targetName)
                            .formatted(Formatting.GRAY))
                    .append(Text.literal("!")
                            .formatted(Formatting.WHITE));

            client.inGameHud.getChatHud().addMessage(message);
            return;
        }

        // Тотем сработал у другого игрока от атаки третьего.
        MutableText message = pulsefx$prefix()
                .append(Text.literal("» ")
                        .formatted(Formatting.DARK_GRAY))
                .append(Text.literal("Игрок ")
                        .formatted(Formatting.WHITE))
                .append(Text.literal(attackerName)
                        .formatted(Formatting.GRAY))
                .append(Text.literal(" снёс тотем игроку ")
                        .formatted(Formatting.WHITE))
                .append(Text.literal(targetName)
                        .formatted(Formatting.GRAY))
                .append(Text.literal("!")
                        .formatted(Formatting.WHITE));

        client.inGameHud.getChatHud().addMessage(message);
    }

    // Проверяет, включён ли Totem Tracker.
    @Unique
    private boolean pulsefx$isEnabled() {
        return FeatureManager.find("Totem Tracker")
                .map(feature -> feature.enabled())
                .orElse(false);
    }

    // Префикс PulseFX с цветом Client Color.
    @Unique
    private MutableText pulsefx$prefix() {
        return Text.literal("PulseFX ")
                .styled(style -> style.withColor(PulseColors.accent()));
    }
}
