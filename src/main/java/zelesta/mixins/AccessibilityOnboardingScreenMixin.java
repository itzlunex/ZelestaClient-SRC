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
    private Widget zelesta$groupContinueWithBody(ThreePartsLayoutWidget threePartsLayoutWidget, Widget widget, Operation<Widget> operation, @Local DirectionalLayoutWidget directionalLayoutWidget) {
        if (!GlassWidgets.enabled()) {
            return (Widget)operation.call(new Object[]{threePartsLayoutWidget, widget});
        } else {
            this.zelesta$body = directionalLayoutWidget;
            return directionalLayoutWidget.add(widget);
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
    private void zelesta$centerBody(ThreePartsLayoutWidget threePartsLayoutWidget, Operation<Void> operation) {
        DirectionalLayoutWidget directionalLayoutWidget = this.zelesta$body;
        if (directionalLayoutWidget != null) {
            int clamped = Math.clamp((long)(threePartsLayoutWidget.getWidth() - 32), 32, 374);
            directionalLayoutWidget.forEachElement(widget -> {
                if (widget instanceof NarratedMultilineTextWidget narratedMultilineTextWidget && narratedMultilineTextWidget.getWidth() != clamped) {
                    narratedMultilineTextWidget.setWidth(clamped);
                    narratedMultilineTextWidget.setMaxWidth(clamped);
                    narratedMultilineTextWidget.updateHeight();
                }
            });
        }

        operation.call(new Object[]{threePartsLayoutWidget});
        if (directionalLayoutWidget != null) {
            directionalLayoutWidget.setY(Math.max(0, (threePartsLayoutWidget.getHeight() - directionalLayoutWidget.getHeight()) / 2));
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
    private boolean zelesta$hideVanillaLogo(LogoDrawer logoDrawer, DrawContext context, int var3, float var4) {
        return !GlassWidgets.enabled();
    }

    @Inject(
        method = {"tickNarratorPrompt"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void zelesta$waitForVisiblePrompt(CallbackInfo ci) {
        if (MinecraftClient.getInstance().getOverlay() != null) {
            ci.cancel();
        }
    }

    @Inject(
        method = {"saveAndRun"},
        at = {@At("TAIL")},
        require = 1
    )
    private void zelesta$finishOnboarding(boolean var1, Runnable action, CallbackInfo ci) {
        if (var1) {
            BootManager.finishOnboarding(MinecraftClient.getInstance());
        }
    }
}
