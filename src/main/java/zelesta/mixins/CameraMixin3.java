package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import zelesta.topka.features.module.impl.render.RealisticCars;
import zelesta.topka.features.module.impl.render.cars.CarController;
import zelesta.topka.features.module.impl.render.cars.CarRenderer;

@Environment(EnvType.CLIENT)
@Mixin({Camera.class})
public abstract class CameraMixin3 {
    @Shadow
    private Entity focusedEntity;
    @Shadow
    private boolean thirdPerson;
    @Shadow
    private float lastTickProgress;

    @ModifyArgs(
        method = {"update"},
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/Camera;setPos(DDD)V"
        )
    )
    private void zelesta$cars_mountFocus(Args args) {
        if (!this.thirdPerson && this.focusedEntity == MinecraftClient.getInstance().player && CarRenderer.cockpitActive()) {
            Vec3d vec = CarRenderer.cockpitPosition(this.lastTickProgress);
            args.set(0, vec.x);
            args.set(1, vec.y);
            args.set(2, vec.z);
        } else if (!this.thirdPerson
            && this.focusedEntity == MinecraftClient.getInstance().player
            && CarController.visible()
            && !CarController.mounted()
            && CarController.boarding(this.lastTickProgress) > 0.0F) {
            Vec3d vec = CarRenderer.seatEye(this.lastTickProgress);
            float f = CarController.boarding(this.lastTickProgress);
            args.set(0, (Double)args.get(0) + (vec.x - (Double)args.get(0)) * (double)f);
            args.set(1, (Double)args.get(1) + (vec.y - (Double)args.get(1)) * (double)f);
            args.set(2, (Double)args.get(2) + (vec.z - (Double)args.get(2)) * (double)f);
        } else if (this.thirdPerson
            && this.focusedEntity == MinecraftClient.getInstance().player
            && CarController.visible()
            && (CarController.mounted() || CarController.boarding(this.lastTickProgress) > 0.0F)) {
            Vec3d vec = CarRenderer.cameraOffset(this.lastTickProgress);
            args.set(0, (Double)args.get(0) + vec.x);
            args.set(1, (Double)args.get(1) + vec.y);
            args.set(2, (Double)args.get(2) + vec.z);
        }
    }

    @ModifyArg(
        method = {"update"},
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/Camera;clipToSpace(F)F"
        ),
        index = 0
    )
    private float zelesta$cars_mountDistance(float var1) {
        if (this.thirdPerson && this.focusedEntity == MinecraftClient.getInstance().player && CarController.visible()) {
            float f = CarController.boarding(this.lastTickProgress);
            float f1 = Math.max(var1, RealisticCars.get().cameraDistance() * CarController.spec().cameraScale() * CarController.scale(CarController.spec()));
            return var1 + (f1 - var1) * f;
        } else {
            return var1;
        }
    }
}
