package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.fog.AtmosphericFogModifier;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.render.fog.FogData;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.features.module.impl.render.CustomFog;

@Environment(EnvType.CLIENT)
@Mixin({AtmosphericFogModifier.class})
public class AtmosphericFogModifierMixin {
    @Inject(
        method = {"applyStartEndModifier"},
        at = {@At("RETURN")}
    )
    private void onApplyStartEnd(FogData var1, Camera var2, ClientWorld var3, float var4, RenderTickCounter var5, CallbackInfo var6) {
        CustomFog customfog = CustomFog.get();
        if (customfog != null && customfog.paintsVanilla()) {
            float f = customfog.distance.getValue();
            float f1 = Math.max(4.0F, f);
            var1.environmentalStart = customfog.fogStart(f1, f);
            var1.environmentalEnd = f1;
            if (customfog.affectSky.getValue()) {
                var1.skyEnd = customfog.skyEnd(f1);
                var1.cloudEnd = f1;
            } else {
                var1.skyEnd = 1000000.0F;
                var1.cloudEnd = 1000000.0F;
            }
        }
    }
}
