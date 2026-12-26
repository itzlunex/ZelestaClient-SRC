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
    private void zelesta$killZoomFov(Camera camera, float var2, boolean var3, CallbackInfoReturnable<Float> cir) {
        KillEffect killEffect = KillEffect.get();
        if (killEffect != null && killEffect.isEnabled()) {
            float zoomFactor = killEffect.zoomFactor();
            if (zoomFactor < 1.0F) {
                cir.setReturnValue(cir.getReturnValueF() * zoomFactor);
            }
        }
    }

    @ModifyReturnValue(
        method = {"getBasicProjectionMatrix"},
        at = {@At("RETURN")}
    )
    private Matrix4f zelesta$killCameraShake(Matrix4f matrix, float var2) {
        if (matrix == null) {
            return matrix;
        } else {
            KillEffect killEffect = KillEffect.get();
            float shakeDegrees = killEffect == null ? 0.0F : killEffect.shakeDegrees();
            return shakeDegrees == 0.0F ? matrix : new Matrix4f(matrix).rotateZ((float)Math.toRadians((double)shakeDegrees));
        }
    }

    @Inject(
        method = {"bobView"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void zelesta$noViewBobbing(MatrixStack matrices, float var2, CallbackInfo ci) {
        if (Removals.hides("View bobbing")) {
            ci.cancel();
        }
    }
}
