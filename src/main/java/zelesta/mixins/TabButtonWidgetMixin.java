package zelesta.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TabButtonWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.screen.GlassWidgets;
import zelesta.topka.other.screen.VanillaScreenRestyle;

@Environment(EnvType.CLIENT)
@Mixin({TabButtonWidget.class})
public abstract class TabButtonWidgetMixin {
    @Unique
    private static final float HIGHLIGHT_FOLLOW = 0.25F;
    @Unique
    private float zelesta$highlight;

    @Shadow
    public abstract boolean isCurrentTab();

    @WrapOperation(
        method = {"renderWidget"},
        require = 1,
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIII)V"
        )}
    )
    private void zelesta$menuTab(DrawContext context, RenderPipeline renderPipeline, Identifier id, int var4, int var5, int var6, int var7, Operation<Void> operation) {
        if (!VanillaScreenRestyle.styled()) {
            operation.call(new Object[]{context, renderPipeline, id, var4, var5, var6, var7});
        } else {
            TabButtonWidget tabButtonWidget = (TabButtonWidget)(Object)this;
            this.zelesta$highlight = this.zelesta$highlight
                + ((this.isCurrentTab() ? 1.0F : (tabButtonWidget.isHovered() ? 0.5F : 0.0F)) - this.zelesta$highlight) * 0.25F;
            GlassWidgets.panel(context, (float)(var4 + 2), (float)(var5 + 2), (float)(var6 - 4), (float)(var7 - 4), this.zelesta$highlight, true);
        }
    }

    @Inject(
        method = {"renderBackgroundTexture"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void zelesta$hideTabBackground(DrawContext context, int var2, int var3, int var4, int var5, CallbackInfo ci) {
        if (VanillaScreenRestyle.styled()) {
            ci.cancel();
        }
    }
}
