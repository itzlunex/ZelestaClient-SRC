package zelesta.hudmixins;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.hud.module.HudModules;
import zelesta.hud.module.impl.CrosshairModule;
import zelesta.hud.module.impl.GlassHotbarModule;
import zelesta.hud.module.impl.GlassScoreboardModule;
import zelesta.hud.module.impl.TitlesModule;
import zelesta.topka.features.module.impl.utils.Panic;

@Environment(EnvType.CLIENT)
@Mixin({InGameHud.class})
public abstract class InGameHudMixin {
    @Shadow
    private Text title;
    @Shadow
    private int titleRemainTicks;
    @Shadow
    private int titleFadeInTicks;
    @Shadow
    private int titleStayTicks;
    @Shadow
    private int titleFadeOutTicks;
    @Unique
    private boolean minee$titleScaled;

    @Inject(
        method = {"renderStatusEffectOverlay"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void minee$hideVanillaEffects(DrawContext var1, RenderTickCounter var2, CallbackInfo var3) {
        if (HudModules.potions() != null && HudModules.potions().hidesVanilla()) {
            var3.cancel();
        }
    }

    @WrapWithCondition(
        method = {"renderCrosshair"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIII)V"
        )}
    )
    private boolean minee$customCrosshair(DrawContext var1, RenderPipeline var2, Identifier var3, int var4, int var5, int var6, int var7) {
        CrosshairModule crosshairmodule = HudModules.crosshair();
        if (crosshairmodule != null && crosshairmodule.isEnabled() && var3.getPath().equals("hud/crosshair")) {
            crosshairmodule.render(var1);
            return false;
        } else {
            return true;
        }
    }

    @Inject(
        method = {"renderHotbar"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void minee$glassHotbar(DrawContext var1, RenderTickCounter var2, CallbackInfo var3) {
        if (!Panic.isPanicActive()) {
            if (HudModules.hotbar() != null && HudModules.hotbar().isEnabled()) {
                var3.cancel();
            } else {
                GlassHotbarModule glasshotbarmodule = HudModules.glassHotbar();
                if (glasshotbarmodule != null && glasshotbarmodule.isEnabled() && MinecraftClient.getInstance().getCameraEntity() instanceof PlayerEntity playerentity) {
                    glasshotbarmodule.renderBackground(var1, playerentity);
                }
            }
        }
    }

    @WrapWithCondition(
        method = {"renderHotbar"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIII)V"
        )}
    )
    private boolean minee$skipVanillaHotbar(DrawContext var1, RenderPipeline var2, Identifier var3, int var4, int var5, int var6, int var7) {
        if (Panic.isPanicActive()) {
            return true;
        } else {
            GlassHotbarModule glasshotbarmodule = HudModules.glassHotbar();
            if (glasshotbarmodule != null && glasshotbarmodule.isEnabled()) {
                String s = var3.getPath();
                return !s.startsWith("hud/hotbar") || s.startsWith("hud/hotbar_attack");
            } else {
                return true;
            }
        }
    }

    @Inject(
        method = {"renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/scoreboard/ScoreboardObjective;)V"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void minee$glassScoreboard(DrawContext var1, ScoreboardObjective var2, CallbackInfo var3) {
        if (!Panic.isPanicActive()) {
            GlassScoreboardModule glassscoreboardmodule = HudModules.glassScoreboard();
            if (glassscoreboardmodule != null && glassscoreboardmodule.isEnabled()) {
                glassscoreboardmodule.render(var1, var2);
                var3.cancel();
            }
        }
    }

    @Inject(
        method = {"renderTitleAndSubtitle"},
        at = {@At("HEAD")}
    )
    private void minee$titleStart(DrawContext var1, RenderTickCounter var2, CallbackInfo var3) {
        TitlesModule titlesmodule = HudModules.titles();
        this.minee$titleScaled = titlesmodule != null && titlesmodule.isEnabled() && this.title != null && this.titleRemainTicks > 0;
        if (this.minee$titleScaled) {
            float f = (float)this.titleRemainTicks - var2.getTickProgress(false);
            float f1 = titlesmodule.scaleFactor(f, this.titleFadeInTicks, this.titleStayTicks, this.titleFadeOutTicks);
            float f2 = (float)var1.getScaledWindowWidth() / 2.0F;
            float f3 = (float)var1.getScaledWindowHeight() / 2.0F;
            var1.getMatrices().pushMatrix();
            var1.getMatrices().translate(f2, f3);
            var1.getMatrices().scale(f1, f1);
            var1.getMatrices().translate(-f2, -f3);
        }
    }

    @Inject(
        method = {"renderTitleAndSubtitle"},
        at = {@At("TAIL")}
    )
    private void minee$titleEnd(DrawContext var1, RenderTickCounter var2, CallbackInfo var3) {
        if (this.minee$titleScaled) {
            var1.getMatrices().popMatrix();
        }

        this.minee$titleScaled = false;
    }
}
