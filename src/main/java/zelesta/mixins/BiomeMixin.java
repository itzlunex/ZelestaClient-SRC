package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.biome.Biome;
import net.minecraft.util.math.BlockPos;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.biome.Biome.Precipitation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.topka.features.module.impl.render.Ambience;

@Environment(EnvType.CLIENT)
@Mixin({Biome.class})
public class BiomeMixin {
    private static boolean isClientThread() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client != null && client.isOnThread();
    }

    @Inject(
        method = {"getPrecipitation"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void forceSnow(BlockPos pos, int var2, CallbackInfoReturnable<Precipitation> cir) {
        if (isClientThread()) {
            Ambience ambience = Ambience.get();
            if (ambience != null && ambience.isEnabled() && ambience.weather.is("Snow")) {
                cir.setReturnValue(Precipitation.SNOW);
            }
        }
    }

    @Inject(
        method = {"hasPrecipitation"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void forcePrecipitation(CallbackInfoReturnable<Boolean> cir) {
        if (isClientThread()) {
            Ambience ambience = Ambience.get();
            if (ambience != null && ambience.isEnabled() && (ambience.weather.is("Rain") || ambience.weather.is("Snow") || ambience.weather.is("Thunder"))) {
                cir.setReturnValue(true);
            }
        }
    }
}
