
package dev.pulsefx.mixin;

import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import net.minecraft.client.render.chunk.ChunkBuilder;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives newly assigned render sections a short downward entrance animation.
 * The stored section position is never modified; only render origin and bounds
 * are offset while the animation is active.
 */
@Mixin(ChunkBuilder.BuiltChunk.class)
public abstract class ChunkAnimationMixin {

    @Unique
    private long pulsefx$animationStartedAt = System.currentTimeMillis();

    @Inject(method = "setSectionPos(J)V", at = @At("TAIL"))
    private void pulsefx$onSectionChanged(long sectionPos, CallbackInfo ci) {
        pulsefx$animationStartedAt = System.currentTimeMillis();
    }

    @Inject(method = "getOrigin()Lnet/minecraft/util/math/BlockPos;", at = @At("RETURN"), cancellable = true)
    private void pulsefx$animateOrigin(CallbackInfoReturnable<BlockPos> cir) {
        int offset = pulsefx$getOffset();
        if (offset > 0) {
            cir.setReturnValue(cir.getReturnValue().add(0, -offset, 0));
        }
    }

    @Inject(method = "getBoundingBox()Lnet/minecraft/util/math/Box;", at = @At("RETURN"), cancellable = true)
    private void pulsefx$animateBounds(CallbackInfoReturnable<Box> cir) {
        int offset = pulsefx$getOffset();
        if (offset > 0) {
            cir.setReturnValue(cir.getReturnValue().offset(0.0, -offset, 0.0));
        }
    }

    @Unique
    private int pulsefx$getOffset() {
        Feature feature = FeatureManager.find("Chunk Animation").orElse(null);
        if (feature == null || !feature.enabled()) {
            return 0;
        }

        double progress = (System.currentTimeMillis() - pulsefx$animationStartedAt) / 550.0;
        if (progress >= 1.0) {
            return 0;
        }

        progress = Math.max(0.0, progress);
        double eased = 1.0 - Math.pow(1.0 - progress, 3.0);
        return (int) Math.ceil((1.0 - eased) * 16.0);
    }
}
