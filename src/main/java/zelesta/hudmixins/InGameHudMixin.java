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
    private void minee$hideVanillaEffects(DrawContext context, RenderTickCounter renderTickCounter, CallbackInfo ci) {
        if (HudModules.potions() != null && HudModules.potions().hidesVanilla()) {
            ci.cancel();
        }
    }

    @WrapWithCondition(
        method = {"renderCrosshair"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIII)V"
        )}
    )
    private boolean minee$customCrosshair(DrawContext context, RenderPipeline renderPipeline, Identifier id, int var4, int var5, int var6, int var7) {
        CrosshairModule crosshair = HudModules.crosshair();
        if (crosshair != null && crosshair.isEnabled() && id.getPath().equals("hud/crosshair")) {
            crosshair.render(context);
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
    private void minee$glassHotbar(DrawContext context, RenderTickCounter renderTickCounter, CallbackInfo ci) {
        if (!Panic.isPanicActive()) {
            if (HudModules.hotbar() != null && HudModules.hotbar().isEnabled()) {
                ci.cancel();
            } else {
                GlassHotbarModule glassHotbar = HudModules.glassHotbar();
                if (glassHotbar != null && glassHotbar.isEnabled() && MinecraftClient.getInstance().getCameraEntity() instanceof PlayerEntity player) {
                    glassHotbar.renderBackground(context, player);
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
    private boolean minee$skipVanillaHotbar(DrawContext context, RenderPipeline renderPipeline, Identifier id, int var4, int var5, int var6, int var7) {
        if (Panic.isPanicActive()) {
            return true;
        } else {
            GlassHotbarModule glassHotbar = HudModules.glassHotbar();
            if (glassHotbar != null && glassHotbar.isEnabled()) {
                String path = id.getPath();
                return !path.startsWith("hud/hotbar") || path.startsWith("hud/hotbar_attack");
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
    private void minee$glassScoreboard(DrawContext context, ScoreboardObjective scoreboardObjective, CallbackInfo ci) {
        if (!Panic.isPanicActive()) {
            GlassScoreboardModule glassScoreboard = HudModules.glassScoreboard();
            if (glassScoreboard != null && glassScoreboard.isEnabled()) {
                glassScoreboard.render(context, scoreboardObjective);
                ci.cancel();
            }
        }
    }

    @Inject(
        method = {"renderTitleAndSubtitle"},
        at = {@At("HEAD")}
    )
    private void minee$titleStart(DrawContext context, RenderTickCounter renderTickCounter, CallbackInfo ci) {
        TitlesModule titles = HudModules.titles();
        this.minee$titleScaled = titles != null && titles.isEnabled() && this.title != null && this.titleRemainTicks > 0;
        if (this.minee$titleScaled) {
            float f = (float)this.titleRemainTicks - renderTickCounter.getTickProgress(false);
            float f1 = titles.scaleFactor(f, this.titleFadeInTicks, this.titleStayTicks, this.titleFadeOutTicks);
            float halfScaledWindowWidth = (float)context.getScaledWindowWidth() / 2.0F;
            float halfScaledWindowHeight = (float)context.getScaledWindowHeight() / 2.0F;
            context.getMatrices().pushMatrix();
            context.getMatrices().translate(halfScaledWindowWidth, halfScaledWindowHeight);
            context.getMatrices().scale(f1, f1);
            context.getMatrices().translate(-halfScaledWindowWidth, -halfScaledWindowHeight);
        }
    }

    @Inject(
        method = {"renderTitleAndSubtitle"},
        at = {@At("TAIL")}
    )
    private void minee$titleEnd(DrawContext context, RenderTickCounter renderTickCounter, CallbackInfo ci) {
        if (this.minee$titleScaled) {
            context.getMatrices().popMatrix();
        }

        this.minee$titleScaled = false;
    }
}
