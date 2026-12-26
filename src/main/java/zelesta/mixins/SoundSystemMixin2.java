package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.sound.SoundCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.topka.features.module.impl.render.cars.CarEngineSound;
import zelesta.topka.features.module.impl.utils.SoundBlocker;

@Environment(EnvType.CLIENT)
@Mixin({SoundSystem.class})
public class SoundSystemMixin2 {
    @Inject(
        method = {"getAdjustedVolume(Lnet/minecraft/client/sound/SoundInstance;)F"},
        at = {@At("HEAD")},
        require = 1
    )
    private void zelesta$duckEnter(SoundInstance var1, CallbackInfoReturnable<Float> var2) {
        CarEngineSound.enter();
    }

    @Inject(
        method = {"getAdjustedVolume(Lnet/minecraft/client/sound/SoundInstance;)F"},
        at = {@At("RETURN")},
        cancellable = true,
        require = 1
    )
    private void zelesta$duckSound(SoundInstance var1, CallbackInfoReturnable<Float> var2) {
        CarEngineSound.exit();
        float f = CarEngineSound.scale(var1, var2.getReturnValueF());
        var2.setReturnValue(SoundBlocker.scaleVolume(var1, f));
    }

    @Inject(
        method = {"getAdjustedVolume(FLnet/minecraft/sound/SoundCategory;)F"},
        at = {@At("RETURN")},
        cancellable = true,
        require = 1
    )
    private void zelesta$duckTicking(float var1, SoundCategory var2, CallbackInfoReturnable<Float> var3) {
        var3.setReturnValue(CarEngineSound.scale(var3.getReturnValueF()));
    }
}
