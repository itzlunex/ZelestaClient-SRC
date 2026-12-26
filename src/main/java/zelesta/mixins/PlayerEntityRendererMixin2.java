package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.topka.features.module.impl.render.RealisticCars;
import zelesta.topka.features.module.impl.render.cars.CarController;
import zelesta.topka.features.module.impl.render.cars.CarRenderer;
import zelesta.topka.features.module.impl.render.cars.NamesHelper;

@Environment(EnvType.CLIENT)
@Mixin({PlayerEntityRenderer.class})
public abstract class PlayerEntityRendererMixin2 {
    @Inject(
        method = {"updateRenderState"},
        at = {@At("TAIL")}
    )
    private void zelesta$cars_mountState(PlayerLikeEntity var1, PlayerEntityRenderState var2, float var3, CallbackInfo var4) {
        if (CarRenderer.isRider(var2)) {
            float f = CarController.boarding(var3);
            float f1 = var2.bodyYaw + var2.relativeHeadYaw;
            if (CarController.mounted()) {
                f1 += CarController.cameraYawOffset(var3);
            }

            var2.bodyYaw = MathHelper.lerpAngleDegrees(f, var2.bodyYaw, CarController.yaw(var3));
            var2.relativeHeadYaw = Math.clamp(MathHelper.wrapDegrees(f1 - var2.bodyYaw), -80.0F, 80.0F);
            var2.limbSwingAmplitude *= 1.0F - f;
            var2.isInSneakingPose = false;
        }
    }

    @Inject(
        method = {"getPositionOffset"},
        at = {@At("RETURN")},
        cancellable = true
    )
    private void zelesta$cars_mountSeat(PlayerEntityRenderState var1, CallbackInfoReturnable<Vec3d> var2) {
        if (CarRenderer.isRider(var1)) {
            var2.setReturnValue(((Vec3d)var2.getReturnValue()).add(CarRenderer.riderOffset(CarRenderer.partialTick())));
        }
    }

    @Inject(
        method = {"setupTransforms"},
        at = {@At("TAIL")}
    )
    private void zelesta$cars_mountAttitude(PlayerEntityRenderState var1, MatrixStack var2, float var3, float var4, CallbackInfo var5) {
        if (CarRenderer.isRider(var1)) {
            float f = CarRenderer.partialTick();
            float f1 = CarController.boarding(f);
            float f2 = 0.70406246F;
            var2.translate(0.0F, f2, 0.0F);
            var2.multiply(RotationAxis.POSITIVE_X.rotation(-CarRenderer.riderPitch(f) * f1 + CarRenderer.riderForward() * f1));
            var2.multiply(RotationAxis.POSITIVE_Z.rotation(-CarRenderer.riderBank(f) * f1));
            NamesHelper.Spec nameshelper$spec = CarController.spec();
            float f3 = nameshelper$spec.riderScale();
            if (nameshelper$spec.car()) {
                float f4 = (nameshelper$spec.height() - nameshelper$spec.seat().y - 0.04F) / 1.17F;
                f3 = Math.min(f4, f3 * 1.04F) * RealisticCars.get().carScale();
            }

            float f5 = 1.0F + (f3 - 1.0F) * f1;
            var2.scale(f5, f5, f5);
            var2.translate(0.0F, -f2, 0.0F);
        }
    }
}
