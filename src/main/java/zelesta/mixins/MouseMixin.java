package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.features.cosmetic.watch.OmnitrixState;

@Environment(EnvType.CLIENT)
@Mixin({Mouse.class})
public abstract class MouseMixin {
    @Inject(
        method = {"onMouseScroll"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$skinWheelScroll(long var1, double var3, double var5, CallbackInfo var7) {
        if (OmnitrixState.INSTANCE.onScroll(var5)) {
            var7.cancel();
        }
    }
}
