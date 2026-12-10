
package dev.pulsefx.mixin;

import dev.pulsefx.feature.FeatureManager;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class FastExpMixin {

    @Shadow
    private int itemUseCooldown;

    @Inject(
            method = "doItemUse",
            at = @At("HEAD")
    )
    private void pulsefx$fastExp(CallbackInfo ci) {

        MinecraftClient client = (MinecraftClient) (Object) this;

        if (client.player == null) {
            return;
        }

        boolean enabled = FeatureManager.find("Fast EXP")
                .map(feature -> feature.enabled())
                .orElse(false);

        if (!enabled) {
            return;
        }

        if (!client.options.useKey.isPressed()) {
            return;
        }

        boolean mainHand =
                client.player.getMainHandStack()
                        .isOf(Items.EXPERIENCE_BOTTLE);

        boolean offHand =
                client.player.getOffHandStack()
                        .isOf(Items.EXPERIENCE_BOTTLE);

        if (mainHand || offHand) {
            itemUseCooldown = 0;
        }
    }
}
