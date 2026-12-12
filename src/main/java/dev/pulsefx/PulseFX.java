
package dev.pulsefx;

import dev.pulsefx.sound.HitSoundManager;
import net.fabricmc.api.ModInitializer;

public final class PulseFX implements ModInitializer {

    @Override
    public void onInitialize() {
        HitSoundManager.register();
    }
}
