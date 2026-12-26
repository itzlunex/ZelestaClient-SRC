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
    private void zelesta$duckEnter(SoundInstance soundInstance, CallbackInfoReturnable<Float> cir) {
        CarEngineSound.enter();
    }

    @Inject(
        method = {"getAdjustedVolume(Lnet/minecraft/client/sound/SoundInstance;)F"},
        at = {@At("RETURN")},
        cancellable = true,
        require = 1
    )
    private void zelesta$duckSound(SoundInstance soundInstance, CallbackInfoReturnable<Float> cir) {
        CarEngineSound.exit();
        float f = CarEngineSound.scale(soundInstance, cir.getReturnValueF());
        cir.setReturnValue(SoundBlocker.scaleVolume(soundInstance, f));
    }

    @Inject(
        method = {"getAdjustedVolume(FLnet/minecraft/sound/SoundCategory;)F"},
        at = {@At("RETURN")},
        cancellable = true,
        require = 1
    )
    private void zelesta$duckTicking(float var1, SoundCategory soundCategory, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(CarEngineSound.scale(cir.getReturnValueF()));
    }
}
