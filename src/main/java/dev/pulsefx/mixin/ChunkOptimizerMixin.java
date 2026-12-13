
package dev.pulsefx.mixin;

import dev.pulsefx.feature.FeatureManager;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.world.ClientWorld;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

@Mixin(WorldRenderer.class)
public abstract class ChunkOptimizerMixin {

    @Unique
    private Map<String, int[]> pulsefx$pendingChunks;

    @Unique
    private boolean pulsefx$flushing;

    @Unique
    private ClientWorld pulsefx$lastWorld;

    @Invoker("scheduleChunkRender")
    protected abstract void pulsefx$invokeScheduleChunkRender(
            int x,
            int y,
            int z,
            boolean important
    );

    @Inject(
            method = "scheduleChunkRender(IIIZ)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void pulsefx$queueChunkRebuild(
            int x,
            int y,
            int z,
            boolean important,
            CallbackInfo ci
    ) {
        boolean enabled = FeatureManager.find("Chunk Optimizer")
                .map(feature -> feature.enabled())
                .orElse(false);

        if (!enabled || important || pulsefx$flushing) {
            return;
        }

        if (pulsefx$pendingChunks == null) {
            pulsefx$pendingChunks = new LinkedHashMap<>();
        }

        String key = x + ":" + y + ":" + z;

        pulsefx$pendingChunks.putIfAbsent(
                key,
                new int[]{x, y, z}
        );

        ci.cancel();
    }

    @Inject(
            method = "render",
            at = @At("HEAD")
    )
    private void pulsefx$processChunkQueue(CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.world != pulsefx$lastWorld) {
            pulsefx$lastWorld = client.world;

            if (pulsefx$pendingChunks != null) {
                pulsefx$pendingChunks.clear();
            }
        }

        if (pulsefx$pendingChunks == null
                || pulsefx$pendingChunks.isEmpty()) {
            return;
        }

        boolean enabled = FeatureManager.find("Chunk Optimizer")
                .map(feature -> feature.enabled())
                .orElse(false);

        int budget = enabled ? 4 : 32;

        pulsefx$flushing = true;

        try {
            Iterator<Map.Entry<String, int[]>> iterator =
                    pulsefx$pendingChunks.entrySet().iterator();

            int processed = 0;

            while (iterator.hasNext() && processed < budget) {
                int[] position = iterator.next().getValue();

                iterator.remove();

                pulsefx$invokeScheduleChunkRender(
                        position[0],
                        position[1],
                        position[2],
                        false
                );

                processed++;
            }
        } finally {
            pulsefx$flushing = false;
        }
    }
}
