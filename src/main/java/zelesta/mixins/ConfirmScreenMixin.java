package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ConfirmScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.screen.VanillaScreenRestyle;

@Environment(EnvType.CLIENT)
@Mixin({ConfirmScreen.class})
public abstract class ConfirmScreenMixin {
    @Inject(
        method = {"refreshWidgetPositions"},
        at = {@At("TAIL")},
        require = 1
    )
    private void zelesta$placeDialogButtons(CallbackInfo var1) {
        VanillaScreenRestyle.layoutDialogButtons((ConfirmScreen)(Object)this);
    }
}
