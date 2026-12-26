package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.screen.GlassWidgets;

@Environment(EnvType.CLIENT)
@Mixin({PressableWidget.class})
public abstract class PressableWidgetMixin extends ClickableWidget {
    @Unique
    private float zelesta$highlight;

    protected PressableWidgetMixin(int var1, int var2, int var3, int var4, Text text) {
        super(var1, var2, var3, var4, text);
    }

    @Inject(
        method = {"drawButton"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void zelesta$drawGlassButton(DrawContext context, CallbackInfo ci) {
        if (GlassWidgets.enabled()) {
            this.zelesta$highlight = this.zelesta$highlight
                + ((GlassWidgets.highlighted(this) && this.active ? 1.0F : 0.0F) - this.zelesta$highlight) * 0.25F;
            GlassWidgets.panel(
                context,
                (float)this.getX(),
                (float)this.getY(),
                (float)this.getWidth(),
                (float)this.getHeight(),
                this.zelesta$highlight,
                this.active,
                this.alpha
            );
            ci.cancel();
        }
    }
}
