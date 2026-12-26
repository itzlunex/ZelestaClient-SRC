package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.screen.GlassWidgets;

@Environment(EnvType.CLIENT)
@Pseudo
@Mixin(
    targets = {"net/caffeinemc/mods/sodium/client/gui/widgets/AbstractWidget"},
    remap = false
)
public abstract class AbstractWidgetMixin {
    @Unique
    private static final int MIN_GLASS_SIZE = 12;
    @Shadow(
        remap = false
    )
    protected boolean hovered;

    @Inject(
        method = {"drawRect"},
        at = {@At("HEAD")},
        cancellable = true,
        remap = false,
        require = 0
    )
    private void zelesta$drawGlassRect(DrawContext var1, int var2, int var3, int var4, int var5, int var6, CallbackInfo var7) {
        if (var4 - var2 >= 12 && var5 - var3 >= 12 && GlassWidgets.enabled()) {
            GlassWidgets.panel(var1, (float)var2, (float)var3, (float)(var4 - var2), (float)(var5 - var3), this.hovered ? 1.0F : 0.0F, true);
            var7.cancel();
        }
    }
}
