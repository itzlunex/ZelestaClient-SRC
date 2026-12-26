package zelesta.mixins;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.NarratedMultilineTextWidget;
import net.minecraft.client.gui.LogoDrawer;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.client.gui.screen.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;
import net.minecraft.client.gui.widget.DirectionalLayoutWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.boot.BootManager;
import zelesta.topka.other.screen.GlassWidgets;

@Environment(EnvType.CLIENT)
@Mixin({AccessibilityOnboardingScreen.class})
public abstract class AccessibilityOnboardingScreenMixin {
    @Unique
    private DirectionalLayoutWidget zelesta$body;

    @WrapOperation(
        method = {"init"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/widget/ThreePartsLayoutWidget;addFooter(Lnet/minecraft/client/gui/widget/Widget;)Lnet/minecraft/client/gui/widget/Widget;"
        )},
        require = 1
    )
    private Widget zelesta$groupContinueWithBody(ThreePartsLayoutWidget var1, Widget var2, Operation<Widget> var3, @Local DirectionalLayoutWidget var4) {
        if (!GlassWidgets.enabled()) {
            return (Widget)var3.call(new Object[]{var1, var2});
        } else {
            this.zelesta$body = var4;
            return var4.add(var2);
        }
    }

    @WrapOperation(
        method = {"refreshWidgetPositions"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/widget/ThreePartsLayoutWidget;refreshPositions()V"
        )},
        require = 1
    )
    private void zelesta$centerBody(ThreePartsLayoutWidget var1, Operation<Void> var2) {
        DirectionalLayoutWidget directionallayoutwidget = this.zelesta$body;
        if (directionallayoutwidget != null) {
            int i = Math.clamp((long)(var1.getWidth() - 32), 32, 374);
            directionallayoutwidget.forEachElement(var1x -> {
                if (var1x instanceof NarratedMultilineTextWidget narratedmultilinetextwidget && narratedmultilinetextwidget.getWidth() != i) {
                    narratedmultilinetextwidget.setWidth(i);
                    narratedmultilinetextwidget.setMaxWidth(i);
                    narratedmultilinetextwidget.updateHeight();
                }
            });
        }

        var2.call(new Object[]{var1});
        if (directionallayoutwidget != null) {
            directionallayoutwidget.setY(Math.max(0, (var1.getHeight() - directionallayoutwidget.getHeight()) / 2));
        }
    }

    @WrapWithCondition(
        method = {"render"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/LogoDrawer;draw(Lnet/minecraft/client/gui/DrawContext;IF)V"
        )},
        require = 1
    )
    private boolean zelesta$hideVanillaLogo(LogoDrawer var1, DrawContext var2, int var3, float var4) {
        return !GlassWidgets.enabled();
    }

    @Inject(
        method = {"tickNarratorPrompt"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void zelesta$waitForVisiblePrompt(CallbackInfo var1) {
        if (MinecraftClient.getInstance().getOverlay() != null) {
            var1.cancel();
        }
    }

    @Inject(
        method = {"saveAndRun"},
        at = {@At("TAIL")},
        require = 1
    )
    private void zelesta$finishOnboarding(boolean var1, Runnable var2, CallbackInfo var3) {
        if (var1) {
            BootManager.finishOnboarding(MinecraftClient.getInstance());
        }
    }
}
