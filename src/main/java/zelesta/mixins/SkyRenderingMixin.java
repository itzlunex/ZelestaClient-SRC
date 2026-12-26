package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.MoonPhase;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.SkyRendering;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.features.module.impl.render.ShaderSky;

@Environment(EnvType.CLIENT)
@Mixin({SkyRendering.class})
public class SkyRenderingMixin {
    @Inject(
        method = {"renderSkyDark"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void cvCancelDarkDisc(CallbackInfo ci) {
        if (ShaderSky.replacesVanilla()) {
            ci.cancel();
        }
    }

    @Inject(
        method = {"renderTopSky"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void cvCancelTopSky(int var1, CallbackInfo ci) {
        if (ShaderSky.replacesVanilla()) {
            ci.cancel();
        }
    }

    @Inject(
        method = {"renderCelestialBodies"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void cvCancelCelestialBodies(MatrixStack matrices, float var2, float var3, float var4, MoonPhase moonPhase, float var6, float var7, CallbackInfo ci) {
        if (ShaderSky.replacesVanilla()) {
            ci.cancel();
        }
    }

    @Inject(
        method = {"renderGlowingSky"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void cvCancelGlowingSky(MatrixStack matrices, float var2, int var3, CallbackInfo ci) {
        if (ShaderSky.replacesVanilla()) {
            ci.cancel();
        }
    }

    @Inject(
        method = {"renderEndSky"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void cvCancelEndSky(CallbackInfo ci) {
        if (ShaderSky.replacesVanilla()) {
            ci.cancel();
        }
    }
}
