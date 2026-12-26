package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.world.LevelLoadingScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.screen.VanillaScreenRestyle;

@Environment(EnvType.CLIENT)
@Mixin({Screen.class, LevelLoadingScreen.class, ProgressScreen.class, ConnectScreen.class})
public abstract class ScreenMixin3 {
    @Inject(
        method = {"render"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void zelesta$menuStyledRender(DrawContext context, int var2, int var3, float var4, CallbackInfo ci) {
        if (VanillaScreenRestyle.render((Screen)(Object)this, context, var2, var3, var4)) {
            ci.cancel();
        }
    }
}
