package zelesta.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.DrawnTextConsumer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.DrawContext.HoverType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import zelesta.topka.other.screen.GlassWidgets;
import zelesta.topka.other.screen.VanillaScreenRestyle;

@Environment(EnvType.CLIENT)
@Mixin({SliderWidget.class})
public abstract class SliderWidgetMixin2 extends ClickableWidget {
    @Unique
    private static final float KNOB_FOLLOW = 0.3F;
    @Unique
    private static final float LABEL_SCALE = 0.82F;
    @Unique
    private static final float LABEL_LIFT = 2.5F;
    @Unique
    private float zelesta$knob = Float.NaN;
    @Unique
    private boolean zelesta$labelScaled;

    protected SliderWidgetMixin2(int var1, int var2, int var3, int var4, Text text) {
        super(var1, var2, var3, var4, text);
    }

    @WrapOperation(
        method = {"renderWidget"},
        require = 1,
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIIII)V"
        )}
    )
    private void zelesta$drawGlassSlider(
        DrawContext context, RenderPipeline renderPipeline, Identifier id, int x, int var5, int width, int var7, int var8, Operation<Void> operation
    ) {
        if (!GlassWidgets.enabled()) {
            operation.call(new Object[]{context, renderPipeline, id, x, var5, width, var7, var8});
        } else {
            boolean flag = width < this.getWidth();
            if (flag) {
                float f = (float)x + (float)width * 0.5F - (float)this.getX();
                this.zelesta$knob = Float.isNaN(this.zelesta$knob) ? f : this.zelesta$knob + (f - this.zelesta$knob) * 0.3F;
                if (GlassWidgets.sliderTrack(
                    context,
                    (float)this.getX(),
                    (float)this.getY(),
                    (float)this.getWidth(),
                    (float)this.getHeight(),
                    (float)this.getX() + this.zelesta$knob,
                    this.active,
                    this.alpha
                )) {
                    return;
                }
            }

            float progress = !flag && !GlassWidgets.highlighted(this) ? 0.0F : 1.0F;
            GlassWidgets.panel(
                context,
                (float)x,
                flag ? (float)(var5 + 1) : (float)var5,
                (float)width,
                flag ? (float)(var7 - 2) : (float)var7,
                progress,
                this.active,
                this.alpha
            );
        }
    }

    @WrapOperation(
        method = {"renderWidget"},
        require = 1,
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;getHoverListener(Lnet/minecraft/client/gui/widget/ClickableWidget;Lnet/minecraft/client/gui/DrawContext$HoverType;)Lnet/minecraft/client/font/DrawnTextConsumer;"
        )}
    )
    private DrawnTextConsumer zelesta$scaleLabel(DrawContext context, ClickableWidget clickableWidget, HoverType hoverType, Operation<DrawnTextConsumer> operation) {
        this.zelesta$labelScaled = GlassWidgets.enabled() && VanillaScreenRestyle.styled();
        if (this.zelesta$labelScaled) {
            float f = (float)this.getX() + (float)this.getWidth() * 0.5F;
            float f1 = (float)this.getY() + (float)this.getHeight() * 0.5F;
            context.getMatrices().pushMatrix();
            context.getMatrices().translate(f, f1 - 2.5F);
            context.getMatrices().scale(0.82F, 0.82F);
            context.getMatrices().translate(-f, -f1);
        }

        return (DrawnTextConsumer)operation.call(new Object[]{context, clickableWidget, hoverType});
    }

    @WrapOperation(
        method = {"renderWidget"},
        require = 1,
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/widget/SliderWidget;drawTextWithMargin(Lnet/minecraft/client/font/DrawnTextConsumer;Lnet/minecraft/text/Text;I)V"
        )}
    )
    private void zelesta$restoreLabel(SliderWidget sliderWidget, DrawnTextConsumer drawnTextConsumer, Text text, int var4, Operation<Void> operation, @Local(argsOnly = true) DrawContext context) {
        operation.call(new Object[]{sliderWidget, drawnTextConsumer, text, var4});
        if (this.zelesta$labelScaled) {
            context.getMatrices().popMatrix();
            this.zelesta$labelScaled = false;
        }
    }
}
