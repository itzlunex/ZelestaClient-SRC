package zelesta.hudmixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.render.state.ItemGuiElementRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.utils.render.Unnamed_Dj;

@Environment(EnvType.CLIENT)
@Mixin({ItemGuiElementRenderState.class})
public class ItemGuiElementRenderStateMixin implements Unnamed_Dj.Callback_az {
    @Unique
    private float minee$itemAlpha;

    @Inject(
        method = {"<init>"},
        at = {@At("RETURN")}
    )
    private void minee$captureItemAlpha(CallbackInfo var1) {
        this.minee$itemAlpha = Unnamed_Dj.selection;
    }

    @Override
    public float minee$alpha() {
        return this.minee$itemAlpha;
    }
}
