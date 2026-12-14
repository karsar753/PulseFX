package dev.pulsefx.mixin;

import dev.pulsefx.render.PulseColors;
import dev.pulsefx.util.ItemGlowState;

import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.item.ItemRenderState.Glint;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ItemRenderState.LayerRenderState.class)
public abstract class ItemGlowLayerMixin {

    /**
     * Режим Glint:
     * включает стандартное зачарованное свечение.
     */
    @ModifyArg(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;submitItem(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/item/ItemDisplayContext;III[ILjava/util/List;Lnet/minecraft/client/render/RenderLayer;Lnet/minecraft/client/render/item/ItemRenderState$Glint;)V"
            ),
            index = 8
    )
    private Glint pulsefx$glint(Glint original) {
        if (ItemGlowState.isActive("glint")) {
            return Glint.STANDARD;
        }

        return original;
    }

    /**
     * Режим Neon:
     * изменяет цвет предмета на основной цвет PulseFX.
     */
    @ModifyArg(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;submitItem(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/item/ItemDisplayContext;III[ILjava/util/List;Lnet/minecraft/client/render/RenderLayer;Lnet/minecraft/client/render/item/ItemRenderState$Glint;)V"
            ),
            index = 4
    )
    private int pulsefx$neonOutline(int original) {
        if (ItemGlowState.isActive("neon")) {
            return PulseColors.accent();
        }

        return original;
    }
}
