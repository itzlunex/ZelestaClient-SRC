package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec2f;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.topka.features.module.impl.render.cars.CarController;

@Environment(EnvType.CLIENT)
@Mixin({ClientPlayerEntity.class})
public abstract class ClientPlayerEntityMixin2 {
    @Inject(
        method = {"applyMovementSpeedFactors"},
        at = {@At("RETURN")},
        cancellable = true
    )
    private void zelesta$cars_driveHeading(Vec2f vec2f, CallbackInfoReturnable<Vec2f> cir) {
        if (CarController.driving()) {
            cir.setReturnValue(CarController.drivingInput((Vec2f)cir.getReturnValue()));
        }
    }
}
