package zelesta.mixins;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.topka.features.module.impl.render.KillEffect;
import zelesta.topka.features.module.impl.render.Removals;

@Environment(EnvType.CLIENT)
@Mixin({GameRenderer.class})
public class GameRendererMixin2 {
    @Inject(
        method = {"getFov"},
        at = {@At("RETURN")},
        cancellable = true
    )
    private void zelesta$killZoomFov(Camera var1, float var2, boolean var3, CallbackInfoReturnable<Float> var4) {
        KillEffect killeffect = KillEffect.get();
        if (killeffect != null && killeffect.isEnabled()) {
            float f = killeffect.zoomFactor();
            if (f < 1.0F) {
                var4.setReturnValue(var4.getReturnValueF() * f);
            }
        }
    }

    @ModifyReturnValue(
        method = {"getBasicProjectionMatrix"},
        at = {@At("RETURN")}
    )
    private Matrix4f zelesta$killCameraShake(Matrix4f var1, float var2) {
        if (var1 == null) {
            return var1;
        } else {
            KillEffect killeffect = KillEffect.get();
            float f = killeffect == null ? 0.0F : killeffect.shakeDegrees();
            return f == 0.0F ? var1 : new Matrix4f(var1).rotateZ((float)Math.toRadians((double)f));
        }
    }

    @Inject(
        method = {"bobView"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void zelesta$noViewBobbing(MatrixStack var1, float var2, CallbackInfo var3) {
        if (Removals.hides("View bobbing")) {
            var3.cancel();
        }
    }
}
