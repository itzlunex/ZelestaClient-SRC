package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.widget.SliderWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.hud.gui.UiSounds;

@Environment(EnvType.CLIENT)
@Mixin({SliderWidget.class})
public class SliderWidgetMixin {
    @Shadow
    protected double value;

    @Inject(
        method = {"setValue"},
        at = {@At("HEAD")},
        require = 1
    )
    private void zelesta$creamyTick(double var1, CallbackInfo ci) {
        double clamped = MathHelper.clamp(var1, 0.0, 1.0);
        if (Math.abs(clamped - this.value) > 1.0E-4) {
            UiSounds.play(UiSounds.Mode_b.SLIDER, 0.85F + 0.3F * (float)clamped);
        }
    }
}
