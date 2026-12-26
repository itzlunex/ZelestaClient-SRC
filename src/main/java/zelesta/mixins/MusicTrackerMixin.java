package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.MusicTracker;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.boot.BootManager;

@Environment(EnvType.CLIENT)
@Mixin({MusicTracker.class})
public class MusicTrackerMixin {
    @Inject(
        method = {"tick"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void zelesta$silenceBoot(CallbackInfo var1) {
        if (BootManager.holdsMusic(MinecraftClient.getInstance())) {
            ((MusicTracker)(Object)this).stop();
            var1.cancel();
        }
    }
}
