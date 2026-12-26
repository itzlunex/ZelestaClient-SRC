package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.engine.Client;
import zelesta.topka.features.module.impl.render.FullBright;
import zelesta.topka.features.module.impl.render.Removals;

@Environment(EnvType.CLIENT)
@Mixin({LightmapTextureManager.class})
public class LightmapTextureManagerMixin {
    @Redirect(
        method = {"update"},
        at = @At(
            value = "INVOKE",
            target = "Ljava/lang/Double;floatValue()F",
            ordinal = 1
        )
    )
    private float night$getGammaValue(Double var1) {
        float f = var1.floatValue();
        if (Client.get() == null) {
            return f;
        } else {
            FullBright fullbright = Client.get().moduleManager().get(FullBright.class);
            if (fullbright != null && fullbright.isEnabled()) {
                if (fullbright.visionMode.is("Gamma")) {
                    return fullbright.gammaLevel.getValue();
                }

                if (fullbright.visionMode.is("Boost")) {
                    return Math.max(f, fullbright.boostLevel.getValue() * 10.0F);
                }
            }

            return f;
        }
    }

    @Inject(
        method = {"getDarkness"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void removeDarknessEffect(CallbackInfoReturnable<Float> var1) {
        if (Removals.hides("Blindness and darkness")) {
            var1.setReturnValue(0.0F);
        }
    }
}
