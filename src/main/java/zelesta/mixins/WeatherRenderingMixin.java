package zelesta.mixins;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.render.WeatherRendering;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.features.module.impl.render.Removals;

@Environment(EnvType.CLIENT)
@Mixin({WeatherRendering.class})
public class WeatherRenderingMixin {
    @Inject(
        method = {"renderPrecipitation"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void zelesta$hideWeather(CallbackInfo ci) {
        if (Removals.hides("Weather")) {
            ci.cancel();
        }
    }

    @WrapWithCondition(
        method = {"addParticlesAndSound"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/world/ClientWorld;addParticleClient(Lnet/minecraft/particle/ParticleEffect;DDDDDD)V"
        )},
        require = 1
    )
    private boolean zelesta$showWeatherParticles(
        ClientWorld world, ParticleEffect particleEffect, double var3, double var5, double var7, double var9, double var11, double var13
    ) {
        return !Removals.hides("Weather particles");
    }
}
