package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.topka.other.utils.render.FovProvider;

@Environment(EnvType.CLIENT)
@Mixin({GameRenderer.class})
public abstract class GameRendererMixin3 {
    @Inject(
        method = {"render"},
        at = {@At("HEAD")}
    )
    private void zelesta$cars_frame(RenderTickCounter var1, boolean var2, CallbackInfo var3) {
        FovProvider.frame();
    }

    @Inject(
        method = {"getFov"},
        at = {@At("RETURN")},
        cancellable = true
    )
    private void zelesta$cars_fov(Camera var1, float var2, boolean var3, CallbackInfoReturnable<Float> var4) {
        if (var3) {
            var4.setReturnValue(FovProvider.fov(var4.getReturnValueF()));
        }
    }
}
