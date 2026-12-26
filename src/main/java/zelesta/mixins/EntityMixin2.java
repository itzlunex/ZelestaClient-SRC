package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.topka.features.module.impl.render.cars.CarCamera;

@Environment(EnvType.CLIENT)
@Mixin({Entity.class})
public abstract class EntityMixin2 {
    @Inject(
        method = {"getRotationVec"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$cars_driverView(float var1, CallbackInfoReturnable<Vec3d> var2) {
        Entity entity = (Entity)(Object)this;
        if (CarCamera.applies(entity)) {
            var2.setReturnValue(CarCamera.view(entity));
        }
    }

    @Inject(
        method = {"getHeadRotationVector"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$cars_driverHeadView(CallbackInfoReturnable<Vec3d> var1) {
        Entity entity = (Entity)(Object)this;
        if (CarCamera.applies(entity)) {
            var1.setReturnValue(CarCamera.view(entity));
        }
    }

    @Inject(
        method = {"getCameraPosVec"},
        at = {@At("RETURN")},
        cancellable = true
    )
    private void zelesta$cars_driverEye(float var1, CallbackInfoReturnable<Vec3d> var2) {
        Entity entity = (Entity)(Object)this;
        if (CarCamera.applies(entity)) {
            var2.setReturnValue(CarCamera.eye(entity, (Vec3d)var2.getReturnValue()));
        }
    }

    @Inject(
        method = {"getEyePos"},
        at = {@At("RETURN")},
        cancellable = true
    )
    private void zelesta$cars_driverEyeNow(CallbackInfoReturnable<Vec3d> var1) {
        Entity entity = (Entity)(Object)this;
        if (CarCamera.applies(entity)) {
            var1.setReturnValue(CarCamera.eye(entity, (Vec3d)var1.getReturnValue()));
        }
    }
}
