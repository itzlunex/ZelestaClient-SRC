package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.screen.FadeAnimation;
import zelesta.topka.other.screen.MenuFrame;
import zelesta.topka.other.screen.VanillaScreenRestyle;

@Environment(EnvType.CLIENT)
@Mixin({Screen.class})
public abstract class ScreenMixin2 {
    @Shadow
    private boolean screenInitialized;
    @Unique
    private boolean zelesta$framedRender;
    @Unique
    private boolean zelesta$firstInit;

    @ModifyVariable(
        method = {"init", "resize"},
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0,
        require = 2
    )
    private int zelesta$frameWidth(int var1) {
        return MenuFrame.width((Screen)(Object)this, var1);
    }

    @ModifyVariable(
        method = {"init", "resize"},
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 1,
        require = 2
    )
    private int zelesta$frameHeight(int var1) {
        return MenuFrame.height((Screen)(Object)this, var1);
    }

    @Inject(
        method = {"init"},
        at = {@At("HEAD")},
        require = 1
    )
    private void zelesta$markFirstInit(int var1, int var2, CallbackInfo ci) {
        this.zelesta$firstInit = !this.screenInitialized;
    }

    @Inject(
        method = {"init"},
        at = {@At("TAIL")},
        require = 1
    )
    private void zelesta$animateOpen(int var1, int var2, CallbackInfo ci) {
        if (this.zelesta$firstInit && VanillaScreenRestyle.styled()) {
            Screen screen = (Screen)(Object)this;
            FadeAnimation.fadeIn(screen.children());
            MenuFrame.opened(screen);
        }
    }

    @Inject(
        method = {"renderWithTooltip"},
        at = {@At("HEAD")},
        require = 1
    )
    private void zelesta$beginFrame(DrawContext context, int var2, int var3, float var4, CallbackInfo ci) {
        FadeAnimation.update();
        this.zelesta$framedRender = MenuFrame.active((Screen)(Object)this);
        if (this.zelesta$framedRender) {
            MenuFrame.begin((Screen)(Object)this, context, var4);
        }
    }

    @ModifyVariable(
        method = {"renderWithTooltip"},
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0,
        require = 1
    )
    private int zelesta$frameMouseX(int var1) {
        return MenuFrame.active((Screen)(Object)this) ? (int)MenuFrame.localX((double)var1) : var1;
    }

    @ModifyVariable(
        method = {"renderWithTooltip"},
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 1,
        require = 1
    )
    private int zelesta$frameMouseY(int var1) {
        return MenuFrame.active((Screen)(Object)this) ? (int)MenuFrame.localY((double)var1) : var1;
    }

    @Inject(
        method = {"renderWithTooltip"},
        at = {@At("TAIL")},
        require = 1
    )
    private void zelesta$endFrame(DrawContext context, int var2, int var3, float var4, CallbackInfo ci) {
        if (this.zelesta$framedRender) {
            MenuFrame.end(context);
        }
    }
}
