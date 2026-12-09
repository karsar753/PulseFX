package dev.pulsefx.mixin;

import dev.pulsefx.feature.FeatureManager;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public abstract class WorldTimeMixin {
    @Inject(method = "getTimeOfDay", at = @At("RETURN"), cancellable = true)
    private void pulsefx$overrideClientTime(CallbackInfoReturnable<Long> cir) {
        World world = (World) (Object) this;
        if (!world.isClient()) return;
        var feature = FeatureManager.find("World Time").orElse(null);
        if (feature == null || !feature.enabled()) return;
        long time = switch (feature.mode().toLowerCase(java.util.Locale.ROOT)) {
            case "morning" -> 1000L;
            case "evening" -> 12000L;
            case "night" -> 18000L;
            default -> 6000L;
        };
        cir.setReturnValue(time);
    }
}
