package zelesta.mixins;

import java.util.List;
import java.util.WeakHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.engine.Client;
import zelesta.topka.features.module.impl.render.Animations;
import zelesta.topka.other.utils.render.PanelTransform;

@Environment(EnvType.CLIENT)
@Mixin({Screen.class})
public abstract class ScreenMixin4 {
    @Unique
    private static final java.util.Map<ClickableWidget, float[]> zelesta$BASE_POS = new WeakHashMap<>();
    @Unique
    private boolean zelesta$scaled;

    @Shadow
    protected abstract List<Element> children();

    @Inject(
        method = {"renderWithTooltip"},
        at = {@At("HEAD")},
        require = 0
    )
    private void zelesta$screenScaleHead(DrawContext var1, int var2, int var3, float var4, CallbackInfo var5) {
        this.zelesta$scaled = false;
        Animations animations = Client.get() != null ? Client.get().moduleManager().get(Animations.class) : null;
        if (animations != null
            && MinecraftClient.getInstance().world != null
            && (Object)this instanceof HandledScreen
            && animations.isEnabled()
            && animations.inventory.getValue()) {
            HandledScreenAccessor HandledScreenAccessor = (HandledScreenAccessor)(Object)this;
            float f = (float)HandledScreenAccessor.getScreenX() + (float)HandledScreenAccessor.getBackgroundWidth() / 2.0F;
            float f1 = (float)HandledScreenAccessor.getScreenY() + (float)HandledScreenAccessor.getBackgroundHeight() / 2.0F;
            PanelTransform.setCenter(f, f1);
            float f2 = PanelTransform.scale();
            float f3 = PanelTransform.slideY();
            var1.getMatrices().pushMatrix();
            var1.getMatrices().translate(f, f1 + f3);
            var1.getMatrices().scale(f2, f2);
            var1.getMatrices().translate(-f, -f1);
            this.zelesta$scaled = true;
            this.zelesta$rideWidgets();
        } else {
            this.zelesta$restoreWidgets();
        }
    }

    @Inject(
        method = {"renderWithTooltip"},
        at = {@At("TAIL")},
        require = 0
    )
    private void zelesta$screenScaleTail(DrawContext var1, int var2, int var3, float var4, CallbackInfo var5) {
        if (this.zelesta$scaled) {
            this.zelesta$scaled = false;
            var1.getMatrices().popMatrix();
            this.zelesta$restoreWidgets();
        }
    }

    @Inject(
        method = {"applyBlur"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 0
    )
    private void zelesta$skipBlur(DrawContext var1, CallbackInfo var2) {
        Animations animations = Client.get() != null ? Client.get().moduleManager().get(Animations.class) : null;
        if (animations != null
            && MinecraftClient.getInstance().world != null
            && (Object)this instanceof HandledScreen
            && animations.isEnabled()
            && animations.inventory.getValue()) {
            var2.cancel();
        }
    }

    @Inject(
        method = {"renderDarkening(Lnet/minecraft/client/gui/DrawContext;IIII)V"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 0
    )
    private void zelesta$skipVanillaDim(DrawContext var1, int var2, int var3, int var4, int var5, CallbackInfo var6) {
        Animations animations = Client.get() != null ? Client.get().moduleManager().get(Animations.class) : null;
        if (animations != null
            && MinecraftClient.getInstance().world != null
            && (Object)this instanceof HandledScreen
            && animations.isEnabled()
            && animations.inventory.getValue()) {
            var6.cancel();
        }
    }

    @Unique
    private void zelesta$rideWidgets() {
        for (Element element : this.children()) {
            if (element instanceof ClickableWidget) {
                ClickableWidget clickablewidget = (ClickableWidget)element;
                float[] afloat = zelesta$BASE_POS.computeIfAbsent(
                    clickablewidget, var0 -> new float[]{(float)var0.getX(), (float)var0.getY(), 0.0F}
                );
                if (afloat[2] == 0.0F) {
                    afloat[2] = 1.0F;
                    float[] afloat1 = PanelTransform.transform(afloat[0], afloat[1]);
                    clickablewidget.setPosition(Math.round(afloat1[0]), Math.round(afloat1[1]));
                }
            }
        }
    }

    @Unique
    private void zelesta$restoreWidgets() {
        for (Element element : this.children()) {
            if (element instanceof ClickableWidget) {
                ClickableWidget clickablewidget = (ClickableWidget)element;
                float[] afloat = zelesta$BASE_POS.get(clickablewidget);
                if (afloat != null && afloat[2] != 0.0F) {
                    clickablewidget.setPosition(Math.round(afloat[0]), Math.round(afloat[1]));
                    afloat[2] = 0.0F;
                }
            }
        }
    }
}
