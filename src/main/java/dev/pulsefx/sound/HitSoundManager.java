package dev.pulsefx.sound;

import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.entity.LivingEntity;

import java.util.Map;

public final class HitSoundManager {

    private static final Map<String, SoundEvent> SOUNDS = Map.of(
            "UwU", registerSound("hit_uwu"),
            "Clime", registerSound("hit_clime"),
            "Pay", registerSound("hit_pay"),
            "SixSeven", registerSound("hit_sixseven"),
            "Poop", registerSound("hit_poop"),
            "Bomb", registerSound("hit_bomb"),
            "bonk", registerSound("hit_bonk")
    );

    private HitSoundManager() {}

    private static SoundEvent registerSound(String name) {
        Identifier id = Identifier.of("pulsefx", name);
        SoundEvent sound = SoundEvent.of(id);
        return Registry.register(Registries.SOUND_EVENT, id, sound);
    }

    public static void play(
            LivingEntity target,
            String soundName,
            float volume
    ) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.world == null || target == null) {
            return;
        }

        SoundEvent sound = SOUNDS.get(soundName);

        if (sound == null) {
            sound = SOUNDS.get("UwU");
        }

        client.world.playSound(
                client.player,
                target.getBlockPos(),
                sound,
                SoundCategory.PLAYERS,
                Math.max(0.0f, Math.min(1.0f, volume)),
                1.0f
        );
    }
}
