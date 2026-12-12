
package dev.pulsefx.sound;

import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;

public final class HitSoundManager {

    private static final Map<String, SoundEvent> SOUNDS = new HashMap<>();

    private HitSoundManager() {}

    public static void register() {
        registerSound("UwU", "hit_uwu");
        registerSound("Clime", "hit_clime");
        registerSound("Pay", "hit_pay");
        registerSound("SixSeven", "hit_sixseven");
        registerSound("Poop", "hit_poop");
        registerSound("Bomb", "hit_bomb");
        registerSound("bonk", "hit_bonk");
    }

    private static void registerSound(String name, String path) {
        Identifier id = Identifier.of("pulsefx", path);
        SoundEvent sound = SoundEvent.of(id);

        Registry.register(Registries.SOUND_EVENT, id, sound);
        SOUNDS.put(name, sound);
    }

    public static void play(
            LivingEntity target,
            String soundName,
            float volume
    ) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.world == null || client.player == null || target == null) {
            return;
        }

        SoundEvent sound = SOUNDS.get(soundName);

        if (sound == null) {
            sound = SOUNDS.get("UwU");
        }

        if (sound == null) {
            return;
        }

        float safeVolume = Math.max(0.0f, Math.min(1.0f, volume));

        client.world.playSoundFromEntity(
                client.player,
                target,
                sound,
                SoundCategory.PLAYERS,
                safeVolume,
                1.0f
        );
    }
}
