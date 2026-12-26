package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.world.ClientWorld.Properties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.features.module.impl.render.Ambience;
import zelesta.topka.features.module.impl.render.Time;

@Environment(EnvType.CLIENT)
@Mixin({Properties.class})
public class PropertiesMixin {
    @Shadow
    private long timeOfDay;

    @Inject(
        method = {"setTimeOfDay"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$overrideTimeOfDay(long var1, CallbackInfo var3) {
        Ambience ambience = Ambience.get();
        if (ambience != null && ambience.isEnabled() && ambience.changeTime.getValue()) {
            this.timeOfDay = ambience.getTicks();
            var3.cancel();
        } else {
            Time time = Time.get();
            if (time != null && time.isEnabled()) {
                this.timeOfDay = time.getTicks();
                var3.cancel();
            }
        }
    }
}
