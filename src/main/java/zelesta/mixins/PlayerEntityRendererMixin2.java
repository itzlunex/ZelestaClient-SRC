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
    private void zelesta$cars_mountState(PlayerLikeEntity playerLikeEntity, PlayerEntityRenderState playerEntityRenderState, float partialTick, CallbackInfo ci) {
        if (CarRenderer.isRider(playerEntityRenderState)) {
            float f = CarController.boarding(partialTick);
            float f1 = playerEntityRenderState.bodyYaw + playerEntityRenderState.relativeHeadYaw;
            if (CarController.mounted()) {
                f1 += CarController.cameraYawOffset(partialTick);
            }

            playerEntityRenderState.bodyYaw = MathHelper.lerpAngleDegrees(f, playerEntityRenderState.bodyYaw, CarController.yaw(partialTick));
            playerEntityRenderState.relativeHeadYaw = Math.clamp(MathHelper.wrapDegrees(f1 - playerEntityRenderState.bodyYaw), -80.0F, 80.0F);
            playerEntityRenderState.limbSwingAmplitude *= 1.0F - f;
            playerEntityRenderState.isInSneakingPose = false;
        }
    }

    @Inject(
        method = {"getPositionOffset"},
        at = {@At("RETURN")},
        cancellable = true
    )
    private void zelesta$cars_mountSeat(PlayerEntityRenderState playerEntityRenderState, CallbackInfoReturnable<Vec3d> cir) {
        if (CarRenderer.isRider(playerEntityRenderState)) {
            cir.setReturnValue(((Vec3d)cir.getReturnValue()).add(CarRenderer.riderOffset(CarRenderer.partialTick())));
        }
    }

    @Inject(
        method = {"setupTransforms"},
        at = {@At("TAIL")}
    )
    private void zelesta$cars_mountAttitude(PlayerEntityRenderState playerEntityRenderState, MatrixStack matrices, float var3, float var4, CallbackInfo ci) {
        if (CarRenderer.isRider(playerEntityRenderState)) {
            float partialTick = CarRenderer.partialTick();
            float f1 = CarController.boarding(partialTick);
            float f2 = 0.70406246F;
            matrices.translate(0.0F, f2, 0.0F);
            matrices.multiply(RotationAxis.POSITIVE_X.rotation(-CarRenderer.riderPitch(partialTick) * f1 + CarRenderer.riderForward() * f1));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotation(-CarRenderer.riderBank(partialTick) * f1));
            NamesHelper.Spec spec = CarController.spec();
            float f3 = spec.riderScale();
            if (spec.car()) {
                float f4 = (spec.height() - spec.seat().y - 0.04F) / 1.17F;
                f3 = Math.min(f4, f3 * 1.04F) * RealisticCars.get().carScale();
            }

            float f5 = 1.0F + (f3 - 1.0F) * f1;
            matrices.scale(f5, f5, f5);
            matrices.translate(0.0F, -f2, 0.0F);
        }
    }
}
