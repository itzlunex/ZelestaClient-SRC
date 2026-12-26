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
    private void zelesta$cars_mountFocus(Args var1) {
        if (!this.thirdPerson && this.focusedEntity == MinecraftClient.getInstance().player && CarRenderer.cockpitActive()) {
            Vec3d vec3d2 = CarRenderer.cockpitPosition(this.lastTickProgress);
            var1.set(0, vec3d2.x);
            var1.set(1, vec3d2.y);
            var1.set(2, vec3d2.z);
        } else if (!this.thirdPerson
            && this.focusedEntity == MinecraftClient.getInstance().player
            && CarController.visible()
            && !CarController.mounted()
            && CarController.boarding(this.lastTickProgress) > 0.0F) {
            Vec3d vec3d1 = CarRenderer.seatEye(this.lastTickProgress);
            float f = CarController.boarding(this.lastTickProgress);
            var1.set(0, (Double)var1.get(0) + (vec3d1.x - (Double)var1.get(0)) * (double)f);
            var1.set(1, (Double)var1.get(1) + (vec3d1.y - (Double)var1.get(1)) * (double)f);
            var1.set(2, (Double)var1.get(2) + (vec3d1.z - (Double)var1.get(2)) * (double)f);
        } else if (this.thirdPerson
            && this.focusedEntity == MinecraftClient.getInstance().player
            && CarController.visible()
            && (CarController.mounted() || CarController.boarding(this.lastTickProgress) > 0.0F)) {
            Vec3d vec3d = CarRenderer.cameraOffset(this.lastTickProgress);
            var1.set(0, (Double)var1.get(0) + vec3d.x);
            var1.set(1, (Double)var1.get(1) + vec3d.y);
            var1.set(2, (Double)var1.get(2) + vec3d.z);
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
