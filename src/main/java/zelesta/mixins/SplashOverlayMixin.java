package zelesta.mixins;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Util;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.boot.BootBackground;
import zelesta.topka.other.boot.BootManager;

@Environment(EnvType.CLIENT)
@Mixin({SplashOverlay.class})
public class SplashOverlayMixin {
    @Shadow
    @Final
    private MinecraftClient client;
    @Shadow
    @Final
    private boolean reloading;
    @Shadow
    private long reloadCompleteTime;
    @Shadow
    private float progress;
    @Unique
    private boolean zelesta$coldStart;
    @Shadow
    private long reloadStartTime;

    @Redirect(
        method = {"render"},
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;fill(IIIII)V"
        ),
        require = 1
    )
    private void zelesta$skipFill(DrawContext context, int var2, int var3, int var4, int var5, int var6) {
    }

    @Redirect(
        method = {"render"},
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIFFIIIIIII)V"
        ),
        require = 1
    )
    private void zelesta$skipLogo(
        DrawContext context,
        RenderPipeline renderPipeline,
        Identifier id,
        int var4,
        int var5,
        float var6,
        float var7,
        int var8,
        int var9,
        int var10,
        int var11,
        int var12,
        int var13,
        int var14
    ) {
    }

    @Redirect(
        method = {"render"},
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screen/SplashOverlay;renderProgressBar(Lnet/minecraft/client/gui/DrawContext;IIIIF)V"
        ),
        require = 1
    )
    private void zelesta$skipBar(SplashOverlay splashOverlay, DrawContext context, int var3, int var4, int var5, int var6, float var7) {
    }

    @Inject(
        method = {"render"},
        at = {@At("TAIL")},
        require = 1
    )
    private void zelesta$bootScreen(DrawContext context, int var2, int var3, float var4, CallbackInfo ci) {
        long now = Util.getMeasuringTimeMs();
        float progress = 1.0F;
        if (!BootManager.greeted()) {
            this.zelesta$coldStart = true;
        }

        if (this.zelesta$coldStart && !BootManager.waitingForOnboarding(this.client)) {
            if (!this.client.getWindow().isMinimized()) {
                context.createNewRootLayer();
                BootBackground.loading(context, progress, this.progress, true);
                BootManager.playWelcome(this.client);
                if (this.reloadCompleteTime >= 0L && BootManager.introOn() && this.client.getOverlay() == (Object)this && BootManager.canBeginIntro(this.client)) {
                    this.client.setOverlay(BootManager.beginIntro(this.client));
                }
            }
        } else {
            if (this.reloadCompleteTime > -1L) {
                progress = 1.0F - Math.min(1.0F, (float)(now - this.reloadCompleteTime) / 1000.0F);
            } else if (this.reloading && this.reloadStartTime > -1L) {
                progress = Math.min(1.0F, (float)(now - this.reloadStartTime) / 500.0F);
            }

            BootBackground.loading(context, progress, this.reloadCompleteTime < 0L ? this.progress : 1.0F, false);
        }
    }
}
