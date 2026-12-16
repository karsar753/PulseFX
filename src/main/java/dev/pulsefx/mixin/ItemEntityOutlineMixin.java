package dev.pulsefx.mixin;

import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.render.PulseColors;

import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class ItemEntityOutlineMixin {

    @Inject(method = "isGlowing", at = @At("HEAD"), cancellable = true)
    private void pulsefx$enableDroppedItemOutline(
            CallbackInfoReturnable<Boolean> cir
    ) {
        Entity entity = (Entity) (Object) this;

        if (!(entity instanceof ItemEntity)) {
            return;
        }

        Feature feature = FeatureManager.find("Item ESP").orElse(null);

        if (feature != null && feature.enabled()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getTeamColorValue", at = @At("HEAD"), cancellable = true)
    private void pulsefx$useClientColorForDroppedItemOutline(
            CallbackInfoReturnable<Integer> cir
    ) {
        Entity entity = (Entity) (Object) this;

        if (!(entity instanceof ItemEntity)) {
            return;
        }

        Feature feature = FeatureManager.find("Item ESP").orElse(null);

        if (feature != null && feature.enabled()) {
            cir.setReturnValue(PulseColors.accent() & 0xFFFFFF);
        }
    }
}
