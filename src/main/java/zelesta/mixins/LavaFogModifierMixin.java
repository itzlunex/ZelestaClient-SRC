package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.fog.LavaFogModifier;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.render.fog.FogData;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.features.module.impl.render.Removals;

@Environment(EnvType.CLIENT)
@Mixin({LavaFogModifier.class})
public class LavaFogModifierMixin {
    @Inject(
        method = {"applyStartEndModifier"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onApplyStartEnd(FogData fogData, Camera camera, ClientWorld world, float var4, RenderTickCounter renderTickCounter, CallbackInfo ci) {
        if (Removals.hides("Lava fog")) {
            fogData.environmentalStart = Float.MAX_VALUE;
            fogData.environmentalEnd = Float.MAX_VALUE;
            fogData.skyEnd = Float.MAX_VALUE;
            fogData.cloudEnd = Float.MAX_VALUE;
            ci.cancel();
        }
    }
}
