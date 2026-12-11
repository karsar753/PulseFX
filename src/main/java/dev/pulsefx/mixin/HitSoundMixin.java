package dev.pulsefx.mixin;

import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.sound.HitSoundManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class HitSoundMixin {

    @Inject(
            method = "playHurtSound",
            at = @At("HEAD"),
            cancellable = true
    )
    private void pulsefx$replaceHurtSound(
            DamageSource damageSource,
            CallbackInfo ci
    ) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null) {
            return;
        }

        LivingEntity target = (LivingEntity) (Object) this;

        // Заменяем звук только при попадании от локального игрока.
        if (target.getAttacker() != client.player) {
            return;
        }

        Feature hitSounds = FeatureManager.find("Hit Sounds")
                .orElse(null);

        if (hitSounds == null || !hitSounds.enabled()) {
            return;
        }

        ci.cancel();

        HitSoundManager.play(
                target,
                hitSounds.hitSound(),
                (float) hitSounds.hitSoundVolume()
        );
    }
}
