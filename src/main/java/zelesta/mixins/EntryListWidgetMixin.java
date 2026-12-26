package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.ContainerWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.screen.GlassWidgets;

@Environment(EnvType.CLIENT)
@Mixin({EntryListWidget.class})
public abstract class EntryListWidgetMixin extends ContainerWidget {
    protected EntryListWidgetMixin(int var1, int var2, int var3, int var4, Text text) {
        super(var1, var2, var3, var4, text);
    }

    @Inject(
        method = {"drawMenuListBackground"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void zelesta$drawGlassList(DrawContext context, CallbackInfo ci) {
        if (GlassWidgets.enabled()) {
            GlassWidgets.panel(
                context,
                (float)(this.getX() + 4),
                (float)(this.getY() + 2),
                (float)(this.getWidth() - 8),
                (float)(this.getHeight() - 4),
                0.0F,
                true
            );
            ci.cancel();
        }
    }

    @Inject(
        method = {"drawHeaderAndFooterSeparators"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void zelesta$hideSeparators(DrawContext context, CallbackInfo ci) {
        if (GlassWidgets.enabled()) {
            ci.cancel();
        }
    }
}
