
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

        if (damageSource.getAttacker() != client.player) {
            return;
        }

        LivingEntity target = (LivingEntity) (Object) this;

        Feature feature = FeatureManager.find("Hit Sounds")
                .orElse(null);

        if (feature == null || !feature.enabled()) {
            return;
        }

        ci.cancel();

        HitSoundManager.play(
                target,
                feature.hitSound(),
                (float) feature.hitSoundVolume()
        );
    }
}
