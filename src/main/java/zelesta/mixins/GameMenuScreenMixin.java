package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.screen.GlassWidgets;
import zelesta.topka.other.screen.PauseMenuLayout;

@Environment(EnvType.CLIENT)
@Mixin({GameMenuScreen.class})
public abstract class GameMenuScreenMixin extends Screen {
    @Unique
    private PauseMenuLayout zelesta$pauseMenu;

    @Shadow
    public abstract boolean shouldShowMenu();

    protected GameMenuScreenMixin(Text var1) {
        super(var1);
    }

    @Inject(
        method = {"init"},
        at = {@At("TAIL")},
        require = 1
    )
    private void zelesta$layoutPauseMenu(CallbackInfo var1) {
        this.zelesta$pauseMenu = GlassWidgets.enabled() && this.shouldShowMenu() ? PauseMenuLayout.of(this) : null;
    }

    @Inject(
        method = {"render"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void zelesta$renderPauseMenu(DrawContext var1, int var2, int var3, float var4, CallbackInfo var5) {
        if (this.zelesta$pauseMenu != null) {
            this.zelesta$pauseMenu.render(this, var1, var2, var3);
            var5.cancel();
        }
    }

    @Inject(
        method = {"renderBackground"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void zelesta$skipPauseBackground(DrawContext var1, int var2, int var3, float var4, CallbackInfo var5) {
        if (this.zelesta$pauseMenu != null) {
            var5.cancel();
        }
    }
}
