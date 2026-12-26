package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.topka.features.module.impl.player.FreeCam;

@Environment(EnvType.CLIENT)
@Mixin({Camera.class})
public abstract class CameraMixin {
    @Inject(
        method = {"isThirdPerson"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$showOwnBody(CallbackInfoReturnable<Boolean> var1) {
        if (FreeCam.isActive()) {
            var1.setReturnValue(true);
        }
    }
}
