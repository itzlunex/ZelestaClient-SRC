package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.topka.features.module.impl.player.NoPush;

@Environment(EnvType.CLIENT)
@Mixin({WorldBorder.class})
public abstract class WorldBorderMixin {
    @Inject(
        method = {"canCollide"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$noBorderPush(Entity var1, Box var2, CallbackInfoReturnable<Boolean> var3) {
        if (var1 == MinecraftClient.getInstance().player) {
            NoPush nopush = NoPush.get();
            if (nopush != null && nopush.isEnabled() && nopush.worldBorder.getValue()) {
                var3.setReturnValue(false);
            }
        }
    }
}
