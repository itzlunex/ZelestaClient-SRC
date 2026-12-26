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

    protected SliderWidgetMixin2(int var1, int var2, int var3, int var4, Text var5) {
        super(var1, var2, var3, var4, var5);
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
        DrawContext var1, RenderPipeline var2, Identifier var3, int var4, int var5, int var6, int var7, int var8, Operation<Void> var9
    ) {
        if (!GlassWidgets.enabled()) {
            var9.call(new Object[]{var1, var2, var3, var4, var5, var6, var7, var8});
        } else {
            boolean flag = var6 < this.getWidth();
            if (flag) {
                float f = (float)var4 + (float)var6 * 0.5F - (float)this.getX();
                this.zelesta$knob = Float.isNaN(this.zelesta$knob) ? f : this.zelesta$knob + (f - this.zelesta$knob) * 0.3F;
                if (GlassWidgets.sliderTrack(
                    var1,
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

            float f1 = !flag && !GlassWidgets.highlighted(this) ? 0.0F : 1.0F;
            GlassWidgets.panel(
                var1,
                (float)var4,
                flag ? (float)(var5 + 1) : (float)var5,
                (float)var6,
                flag ? (float)(var7 - 2) : (float)var7,
                f1,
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
    private DrawnTextConsumer zelesta$scaleLabel(DrawContext var1, ClickableWidget var2, HoverType var3, Operation<DrawnTextConsumer> var4) {
        this.zelesta$labelScaled = GlassWidgets.enabled() && VanillaScreenRestyle.styled();
        if (this.zelesta$labelScaled) {
            float f = (float)this.getX() + (float)this.getWidth() * 0.5F;
            float f1 = (float)this.getY() + (float)this.getHeight() * 0.5F;
            var1.getMatrices().pushMatrix();
            var1.getMatrices().translate(f, f1 - 2.5F);
            var1.getMatrices().scale(0.82F, 0.82F);
            var1.getMatrices().translate(-f, -f1);
        }

        return (DrawnTextConsumer)var4.call(new Object[]{var1, var2, var3});
    }

    @WrapOperation(
        method = {"renderWidget"},
        require = 1,
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/widget/SliderWidget;drawTextWithMargin(Lnet/minecraft/client/font/DrawnTextConsumer;Lnet/minecraft/text/Text;I)V"
        )}
    )
    private void zelesta$restoreLabel(SliderWidget var1, DrawnTextConsumer var2, Text var3, int var4, Operation<Void> var5, @Local(argsOnly = true) DrawContext var6) {
        var5.call(new Object[]{var1, var2, var3, var4});
        if (this.zelesta$labelScaled) {
            var6.getMatrices().popMatrix();
            this.zelesta$labelScaled = false;
        }
    }
}
