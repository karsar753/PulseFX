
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

// ФУНКЦИЯ TOTEM TRACKER: отслеживание игроков, потерявших тотем.
@Mixin(ClientPlayNetworkHandler.class)
public abstract class TotemTrackerMixin {

    // ФУНКЦИЯ TOTEM TRACKER:
    // Хранит ID последнего атакующего для каждого получившего урон игрока.
    @Unique
    private final Map<Integer, Integer> pulsefx$lastAttackers =
            new HashMap<>();

    // ФУНКЦИЯ TOTEM TRACKER:
    // Запоминает атакующего при получении пакета об уроне.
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

        // Получает ID пострадавшего и предполагаемого атакующего.
        int victimId = packet.entityId();
        int attackerId = packet.sourceCauseId();

        // Если основной источник не определён, проверяет прямой источник.
        if (attackerId < 0) {
            attackerId = packet.sourceDirectId();
        }

        // Запоминает атакующего, если он определён и не совпадает с целью.
        if (attackerId >= 0 && attackerId != victimId) {
            pulsefx$lastAttackers.put(victimId, attackerId);
        }
    }

    // ФУНКЦИЯ TOTEM TRACKER:
    // Проверяет пакет статуса, сообщающий об использовании тотема.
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

        // Статус 35 соответствует срабатыванию тотема.
        if (packet.getStatus() != 35) {
            return;
        }

        MinecraftClient client =
                MinecraftClient.getInstance();

        // Проверяет наличие игрока и загруженного мира.
        if (client.player == null || client.world == null) {
            return;
        }

        // Получает сущность, для которой сработал тотем.
        Entity entity = packet.getEntity(client.world);

        if (!(entity instanceof PlayerEntity target)) {
            return;
        }

        // Извлекает ID последнего атакующего и удаляет запись из карты.
        Integer attackerId =
                pulsefx$lastAttackers.remove(target.getId());

        if (attackerId == null) {
            return;
        }

        // Находит атакующего в текущем мире.
        Entity attacker =
                client.world.getEntityById(attackerId);

        if (!(attacker instanceof PlayerEntity attackerPlayer)) {
            return;
        }

        // Получает имена пострадавшего и атакующего.
        String targetName =
                target.getName().getString();

        String attackerName =
                attackerPlayer.getName().getString();

        // ФУНКЦИЯ TOTEM TRACKER:
        // Сообщает, кто снёс тотем самому игроку.
        if (target == client.player) {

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

        // ФУНКЦИЯ TOTEM TRACKER:
        // Сообщает игроку, чей тотем он снёс.
        } else if (attackerPlayer == client.player) {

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
        }
    }

    // ФУНКЦИЯ TOTEM TRACKER:
    // Проверяет, включена ли функция в FeatureManager.
    @Unique
    private boolean pulsefx$isEnabled() {
        return FeatureManager.find("Totem Tracker")
                .map(feature -> feature.enabled())
                .orElse(false);
    }

    // ФУНКЦИЯ TOTEM TRACKER:
    // Создаёт цветной префикс PulseFX для сообщений в чате.
    @Unique
    private MutableText pulsefx$prefix() {
        return Text.literal("PulseFX ")
                .styled(style -> style.withColor(PulseColors.accent()));
    }
}
