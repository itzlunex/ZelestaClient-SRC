package zelesta.mixins;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.NarratedMultilineTextWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.screen.GlassWidgets;

@Environment(EnvType.CLIENT)
@Mixin({NarratedMultilineTextWidget.class})
public abstract class NarratedMultilineTextWidgetMixin extends ClickableWidget {
    protected NarratedMultilineTextWidgetMixin(int var1, int var2, int var3, int var4, Text text) {
        super(var1, var2, var3, var4, text);
    }

    @Inject(
        method = {"renderWidget"},
        at = {@At("HEAD")},
        require = 1
    )
    private void zelesta$drawGlassBox(DrawContext context, int var2, int var3, float var4, CallbackInfo ci) {
        if (GlassWidgets.enabled()) {
            GlassWidgets.panel(
                context,
                (float)this.getX(),
                (float)this.getY(),
                (float)this.getWidth(),
                (float)this.getHeight(),
                GlassWidgets.highlighted(this) ? 1.0F : 0.0F,
                true,
                this.alpha
            );
        }
    }

    @WrapWithCondition(
        method = {"renderWidget"},
        require = 1,
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;fill(IIIII)V"
        )}
    )
    private boolean zelesta$skipVanillaFill(DrawContext context, int var2, int var3, int var4, int var5, int var6) {
        return !GlassWidgets.enabled();
    }

    @WrapWithCondition(
        method = {"renderWidget"},
        require = 1,
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawStrokedRectangle(IIIII)V"
        )}
    )
    private boolean zelesta$skipVanillaBorder(DrawContext context, int var2, int var3, int var4, int var5, int var6) {
        return !GlassWidgets.enabled();
    }
}
