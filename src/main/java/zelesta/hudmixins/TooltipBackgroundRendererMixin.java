package zelesta.hudmixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.TooltipBackgroundRenderer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.hud.module.HudModules;
import zelesta.hud.module.impl.GlassTooltipsModule;

@Environment(EnvType.CLIENT)
@Mixin({TooltipBackgroundRenderer.class})
public abstract class TooltipBackgroundRendererMixin {
    @Inject(
        method = {"render"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private static void minee$glassTooltip(DrawContext var0, int var1, int var2, int var3, int var4, @Nullable Identifier var5, CallbackInfo var6) {
        GlassTooltipsModule glasstooltipsmodule = HudModules.glassTooltips();
        if (glasstooltipsmodule != null && glasstooltipsmodule.isEnabled() && var5 == null) {
            glasstooltipsmodule.renderBackground(var0, var1, var2, var3, var4, 0);
            var6.cancel();
        }
    }
}
