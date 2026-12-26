package zelesta.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zelesta.topka.other.screen.GlassWidgets;

@Environment(EnvType.CLIENT)
@Mixin({TextFieldWidget.class})
public abstract class TextFieldWidgetMixin extends ClickableWidget {
    protected TextFieldWidgetMixin(int var1, int var2, int var3, int var4, Text text) {
        super(var1, var2, var3, var4, text);
    }

    @WrapOperation(
        method = {"renderWidget"},
        require = 1,
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIII)V"
        )}
    )
    private void zelesta$drawGlassField(DrawContext context, RenderPipeline renderPipeline, Identifier id, int x, int y, int width, int height, Operation<Void> operation) {
        if (!GlassWidgets.enabled()) {
            operation.call(new Object[]{context, renderPipeline, id, x, y, width, height});
        } else {
            GlassWidgets.panel(context, (float)x, (float)y, (float)width, (float)height, this.isFocused() ? 1.0F : 0.0F, this.active, this.alpha);
        }
    }
}
