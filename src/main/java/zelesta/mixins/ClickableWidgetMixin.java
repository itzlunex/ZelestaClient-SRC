package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.client.gui.widget.ClickableWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.hud.gui.UiSounds;

@Environment(EnvType.CLIENT)
@Mixin({ClickableWidget.class})
public class ClickableWidgetMixin {
    @Inject(
        method = {"playClickSound"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private static void zelesta$creamyClick(SoundManager soundManager, CallbackInfo ci) {
        if (!UiSounds.muted(UiSounds.Category.MENU)) {
            UiSounds.play(UiSounds.Mode_b.PRESS);
            ci.cancel();
        }
    }
}
