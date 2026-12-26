package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.widget.TextFieldWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.hud.gui.UiSounds;

@Environment(EnvType.CLIENT)
@Mixin({TextFieldWidget.class})
public class TextFieldWidgetMixin2 {
    @Inject(
        method = {"charTyped"},
        at = {@At("RETURN")}
    )
    private void zelesta$typeSound(CharInput charInput, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) {
            UiSounds.play(charInput.codepoint() == 32 ? UiSounds.Mode_b.CHARACTER_SPACE : UiSounds.Mode_b.CHARACTER);
        }
    }

    @Inject(
        method = {"keyPressed"},
        at = {@At("RETURN")}
    )
    private void zelesta$eraseSound(KeyInput keyInput, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && (keyInput.key() == 259 || keyInput.key() == 261)) {
            UiSounds.play(UiSounds.Mode_b.CHARACTER_ERASE);
        }
    }
}
