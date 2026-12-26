package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.world.LevelLoadingScreen;
import net.minecraft.client.gui.screen.MessageScreen;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.screen.VanillaScreenRestyle;

@Environment(EnvType.CLIENT)
@Mixin({LevelLoadingScreen.class, MessageScreen.class})
public abstract class LevelLoadingScreenMixin {
    @Inject(
        method = {"renderBackground"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void zelesta$skipVanillaBackground(DrawContext var1, int var2, int var3, float var4, CallbackInfo var5) {
        if (VanillaScreenRestyle.handles((Screen)(Object)this)) {
            var5.cancel();
        }
    }
}
