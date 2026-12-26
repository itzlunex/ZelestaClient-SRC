package zelesta.mixins;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zelesta.topka.features.module.impl.render.Removals;
import zelesta.topka.features.module.impl.render.SmoothCamera;

@Environment(EnvType.CLIENT)
@Mixin({AbstractClientPlayerEntity.class})
public class AbstractClientPlayerEntityMixin2 {
    @ModifyReturnValue(
        method = {"getFovMultiplier"},
        at = {@At("RETURN")},
        require = 1
    )
    private float zelesta$noDynamicFov(float var1) {
        if (Removals.hides("Dynamic FOV")) {
            return 1.0F;
        } else {
            SmoothCamera smoothCamera = SmoothCamera.get();
            return smoothCamera != null ? smoothCamera.stabilizeFov(var1) : var1;
        }
    }
}
