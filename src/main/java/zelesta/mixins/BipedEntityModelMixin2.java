package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.model.ModelPart;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.features.module.impl.render.cars.CarController;
import zelesta.topka.features.module.impl.render.cars.CarRenderer;
import zelesta.topka.features.module.impl.render.cars.NamesHelper;

@Environment(EnvType.CLIENT)
@Mixin({BipedEntityModel.class})
public abstract class BipedEntityModelMixin2 {
    @Shadow
    @Final
    public ModelPart rightArm;
    @Shadow
    @Final
    public ModelPart leftArm;
    @Shadow
    @Final
    public ModelPart rightLeg;
    @Shadow
    @Final
    public ModelPart leftLeg;

    @Inject(
        method = {"setAngles"},
        at = {@At("TAIL")}
    )
    private void zelesta$cars_mountPose(BipedEntityRenderState bipedEntityRenderState, CallbackInfo ci) {
        if (bipedEntityRenderState instanceof PlayerEntityRenderState playerEntityRenderState && CarRenderer.isRider(playerEntityRenderState)) {
            float partialTick = CarRenderer.partialTick();
            float f1 = CarController.boarding(partialTick);
            NamesHelper.Spec spec = CarController.spec();
            boolean bike = spec.bike();
            boolean flag1 = spec.kind() == NamesHelper.CarKind.BICYCLE;
            boolean flag2 = spec.kind() == NamesHelper.CarKind.QUAD;
            float f2 = flag1 ? CarController.crank(partialTick) : 0.0F;
            float f3 = flag1 ? (float)Math.sin((double)f2) * 0.42F : 0.0F;
            float f4 = flag1 ? -((float)Math.sin((double)f2)) * 0.42F : 0.0F;
            float f5 = flag1 ? 0.28F : (bike ? 0.22F : (flag2 ? 0.26F : 0.08F));
            float f6 = flag1 ? -1.05F : (bike ? -1.1F : (flag2 ? -1.05F : -1.3F));
            this.rightLeg.pitch = MathHelper.lerp(f1, this.rightLeg.pitch, f6 + f3);
            this.leftLeg.pitch = MathHelper.lerp(f1, this.leftLeg.pitch, f6 + f4);
            this.rightLeg.yaw = MathHelper.lerp(f1, this.rightLeg.yaw, f5);
            this.leftLeg.yaw = MathHelper.lerp(f1, this.leftLeg.yaw, -f5);
            this.rightLeg.roll = MathHelper.lerp(f1, this.rightLeg.roll, 0.04F);
            this.leftLeg.roll = MathHelper.lerp(f1, this.leftLeg.roll, -0.04F);
            if (!bipedEntityRenderState.isUsingItem && bipedEntityRenderState.handSwingProgress <= 0.0F) {
                float f7 = spec.reach();
                float f8 = CarController.steering(partialTick) * (bike ? 0.16F : 0.22F);
                this.rightArm.pitch = MathHelper.lerp(f1, this.rightArm.pitch, f7 + f8);
                this.leftArm.pitch = MathHelper.lerp(f1, this.leftArm.pitch, f7 - f8);
                this.rightArm.yaw = MathHelper.lerp(f1, this.rightArm.yaw, bike ? 0.1F : -0.18F);
                this.leftArm.yaw = MathHelper.lerp(f1, this.leftArm.yaw, bike ? -0.1F : 0.18F);
                this.rightArm.roll = MathHelper.lerp(f1, this.rightArm.roll, 0.02F);
                this.leftArm.roll = MathHelper.lerp(f1, this.leftArm.roll, -0.02F);
            }
        }
    }
}
