package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.screen.GlassWidgets;
import zelesta.topka.other.screen.MainMenuScreen;
import zelesta.topka.other.screen.MenuFrame;
import zelesta.topka.other.screen.VanillaScreenRestyle;

@Environment(EnvType.CLIENT)
@Mixin({Screen.class})
public abstract class ScreenMixin {
    @Inject(
        method = {"renderBackground"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void zelesta$menuWorldBackground(DrawContext context, int var2, int var3, float var4, CallbackInfo ci) {
        if (VanillaScreenRestyle.handles((Screen)(Object)this) || MenuFrame.active((Screen)(Object)this)) {
            ci.cancel();
        } else if (MinecraftClient.getInstance().world != null && VanillaScreenRestyle.styled()) {
            VanillaScreenRestyle.settingsCard((Screen)(Object)this);
            ci.cancel();
        } else if (MinecraftClient.getInstance().world == null && GlassWidgets.enabled() && MainMenuScreen.renderSharedBackground()) {
            context.fill(0, 0, context.getScaledWindowWidth(), context.getScaledWindowHeight(), 805306368);
            ci.cancel();
        }
    }
}
