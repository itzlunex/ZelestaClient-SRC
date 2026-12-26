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
    protected TextFieldWidgetMixin(int var1, int var2, int var3, int var4, Text var5) {
        super(var1, var2, var3, var4, var5);
    }

    @WrapOperation(
        method = {"renderWidget"},
        require = 1,
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIII)V"
        )}
    )
    private void zelesta$drawGlassField(DrawContext var1, RenderPipeline var2, Identifier var3, int var4, int var5, int var6, int var7, Operation<Void> var8) {
        if (!GlassWidgets.enabled()) {
            var8.call(new Object[]{var1, var2, var3, var4, var5, var6, var7});
        } else {
            GlassWidgets.panel(var1, (float)var4, (float)var5, (float)var6, (float)var7, this.isFocused() ? 1.0F : 0.0F, this.active, this.alpha);
        }
    }
}
