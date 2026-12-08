package dev.pulsefx.mixin;

import dev.pulsefx.feature.FeatureManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerListHud.class)
public abstract class ClientDisplayMixin {
    @Inject(method = "getPlayerName(Lnet/minecraft/client/network/PlayerListEntry;)Lnet/minecraft/text/Text;", at = @At("RETURN"), cancellable = true)
    private void pulsefx$appendClientBadge(PlayerListEntry entry, CallbackInfoReturnable<Text> cir) {
        if (!FeatureManager.find("Client Display").map(f -> f.enabled()).orElse(false)) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && entry.getProfile().getName().equalsIgnoreCase(client.player.getName().getString())) {
            cir.setReturnValue(cir.getReturnValue().copy().append(Text.literal(" ✦")));
        }
    }
}
