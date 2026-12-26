package zelesta.mixins;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zelesta.topka.features.module.impl.render.Ambience;

@Environment(EnvType.CLIENT)
@Mixin({World.class})
public class WorldMixin {
    @ModifyReturnValue(
        method = {"getRainGradient"},
        at = {@At("RETURN")}
    )
    private float cvRain(float var1) {
        if (!((World)(Object)this).isClient()) {
            return var1;
        } else {
            Ambience ambience = Ambience.get();
            if (ambience != null && ambience.isEnabled() && !ambience.weather.is("Default")) {
                return ambience.weather.is("Clear") ? 0.0F : 1.0F;
            } else {
                return var1;
            }
        }
    }

    @ModifyReturnValue(
        method = {"getThunderGradient"},
        at = {@At("RETURN")}
    )
    private float cvThunder(float var1) {
        if (!((World)(Object)this).isClient()) {
            return var1;
        } else {
            Ambience ambience = Ambience.get();
            return ambience != null && ambience.isEnabled() && ambience.weather.is("Thunder") ? 1.0F : var1;
        }
    }
}
