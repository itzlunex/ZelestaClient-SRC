package zelesta.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.client.sound.SoundSystem.PlayResult;
import net.minecraft.client.sound.Channel.SourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.topka.features.module.impl.render.Removals;
import zelesta.topka.features.module.impl.utils.Panic;
import zelesta.topka.features.module.impl.utils.SoundBlocker;
import zelesta.topka.other.utils.sound.SoundEffects;

@Environment(EnvType.CLIENT)
@Mixin({SoundSystem.class})
public abstract class SoundSystemMixin {
    @Shadow
    private java.util.Map<SoundInstance, SourceManager> sources;

    @Inject(
        method = {"play(Lnet/minecraft/client/sound/SoundInstance;)Lnet/minecraft/client/sound/SoundSystem$PlayResult;"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void zelesta$muteSelectedSounds(SoundInstance var1, CallbackInfoReturnable<PlayResult> var2) {
        if (Removals.mutes(var1.getId()) || SoundBlocker.shouldMute(var1) || Panic.isPanicActive() && isClientSound(var1)) {
            var2.setReturnValue(PlayResult.NOT_STARTED);
        }
    }

    @Inject(
        method = {"play(Lnet/minecraft/client/sound/SoundInstance;I)V"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void zelesta$muteDelayedSounds(SoundInstance var1, int var2, CallbackInfo var3) {
        if (Removals.mutes(var1.getId()) || SoundBlocker.shouldMute(var1) || Panic.isPanicActive() && isClientSound(var1)) {
            var3.cancel();
        }
    }

    @ModifyExpressionValue(
        method = {"play(Lnet/minecraft/client/sound/SoundInstance;)Lnet/minecraft/client/sound/SoundSystem$PlayResult;"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/sound/SoundSystem;getAdjustedVolume(FLnet/minecraft/sound/SoundCategory;)F"
        )},
        require = 1
    )
    private float zelesta$dampenSelectedSounds(float var1, @Local(argsOnly = true) SoundInstance var2) {
        return SoundBlocker.scaleVolume(var2, var1);
    }

    @Unique
    private static boolean isClientSound(SoundInstance var0) {
        String s = var0.getId().getNamespace();
        return s.equals("zelesta") || s.equals("client");
    }

    @Inject(
        method = {"play(Lnet/minecraft/client/sound/SoundInstance;I)V"},
        at = {@At("RETURN")}
    )
    private void zelesta$onSoundPlayed(SoundInstance var1, int var2, CallbackInfo var3) {
        SoundEffects soundeffects = SoundEffects.getInstance();
        if (soundeffects.isActive()) {
            SourceManager sourcemanager = this.sources.get(var1);
            if (sourcemanager != null) {
                try {
                    sourcemanager.run(var2x -> soundeffects.injectToSource(var1, ((SourceAccessor)var2x).getPointer()));
                } catch (Exception var7) {
                }
            }
        }
    }
}
