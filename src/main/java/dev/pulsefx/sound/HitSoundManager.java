package dev.pulsefx.sound;

import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;

/** Client-side hit feedback. The callback fires when the player attacks an entity. */
public final class HitSoundManager {
    private HitSoundManager() {}

    public static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            Feature feature = FeatureManager.find("Hit Sounds").orElse(null);
            if (feature == null || !feature.enabled() || player != MinecraftClient.getInstance().player) {
                return ActionResult.PASS;
            }

            SoundEvent sound = switch (feature.mode().toLowerCase(java.util.Locale.ROOT)) {
                case "pop" -> SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;
                case "bell" -> SoundEvents.BLOCK_NOTE_BLOCK_PLING.value();
                case "click" -> SoundEvents.UI_BUTTON_CLICK.value();
                default -> SoundEvents.ENTITY_PLAYER_ATTACK_STRONG;
            };
            float volume = (float) Math.max(0.05, Math.min(1.0, feature.size() * 0.20));
            float pitch = (float) Math.max(0.5, Math.min(2.0, 0.75 + feature.speed() * 0.25));
            player.playSound(sound, volume, pitch);
            return ActionResult.PASS;
        });
    }
}
