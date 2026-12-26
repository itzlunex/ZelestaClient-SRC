package zelesta.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Util;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.widget.ContainerWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.screen.VanillaScreenRestyle;

@Environment(EnvType.CLIENT)
@Mixin({EntryListWidget.class})
public abstract class EntryListWidgetMixin2 extends ContainerWidget {
    @Unique
    private static final double SCROLL_SPEED = 16.0;
    @Unique
    private static final double SETTLED = 0.01;
    @Unique
    private double zelesta$scrollTarget = Double.NaN;
    @Unique
    private double zelesta$appliedScroll;
    @Unique
    private long zelesta$lastFrameAt;

    protected EntryListWidgetMixin2(int var1, int var2, int var3, int var4, Text text) {
        super(var1, var2, var3, var4, text);
    }

    public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
        if (VanillaScreenRestyle.styled() && this.visible) {
            double d0 = Double.isNaN(this.zelesta$scrollTarget) ? this.getScrollY() : this.zelesta$scrollTarget;
            this.zelesta$scrollTarget = MathHelper.clamp(d0 - var7 * this.getDeltaYPerScroll(), 0.0, (double)this.getMaxScrollY());
            this.zelesta$appliedScroll = this.getScrollY();
            this.zelesta$lastFrameAt = Util.getMeasuringTimeMs();
            return true;
        } else {
            return super.mouseScrolled(var1, var3, var5, var7);
        }
    }

    @Inject(
        method = {"renderWidget"},
        at = {@At("HEAD")},
        require = 1
    )
    private void zelesta$advanceScroll(DrawContext context, int var2, int var3, float var4, CallbackInfo ci) {
        if (!Double.isNaN(this.zelesta$scrollTarget)) {
            if (this.getScrollY() != this.zelesta$appliedScroll) {
                this.zelesta$scrollTarget = Double.NaN;
            } else {
                long now = Util.getMeasuringTimeMs();
                double clamped = MathHelper.clamp((double)(now - this.zelesta$lastFrameAt) / 1000.0, 0.0, 0.1);
                this.zelesta$lastFrameAt = now;
                double d1 = this.getScrollY() + (this.zelesta$scrollTarget - this.getScrollY()) * (1.0 - Math.exp(-16.0 * clamped));
                boolean flag = Math.abs(this.zelesta$scrollTarget - d1) < 0.01;
                this.setScrollY(flag ? this.zelesta$scrollTarget : d1);
                this.zelesta$appliedScroll = this.getScrollY();
                if (flag) {
                    this.zelesta$scrollTarget = Double.NaN;
                }
            }
        }
    }

    @WrapOperation(
        method = {"renderWidget"},
        require = 1,
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/widget/EntryListWidget;renderList(Lnet/minecraft/client/gui/DrawContext;IIF)V"
        )}
    )
    private void zelesta$renderSubPixel(EntryListWidget<?> entryListWidget, DrawContext context, int var3, int var4, float var5, Operation<Void> operation) {
        double scrollY = this.getScrollY();
        float deltaScrollY = (float)(scrollY - Math.floor(scrollY));
        if (deltaScrollY != 0.0F && VanillaScreenRestyle.styled()) {
            context.getMatrices().pushMatrix();
            context.getMatrices().translate(0.0F, -deltaScrollY);
            operation.call(new Object[]{entryListWidget, context, var3, var4, var5});
            context.getMatrices().popMatrix();
        } else {
            operation.call(new Object[]{entryListWidget, context, var3, var4, var5});
        }
    }
}
