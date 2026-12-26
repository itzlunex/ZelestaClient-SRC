package zelesta.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.hud.bar.Bar;
import net.minecraft.client.gui.hud.bar.ExperienceBar;
import net.minecraft.client.gui.hud.bar.LocatorBar;
import net.minecraft.entity.Entity;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.AttackIndicator;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.engine.Client;
import zelesta.hud.module.HudModule;
import zelesta.hud.module.HudModules;
import zelesta.topka.features.command.impl.CommandListScreen;
import zelesta.topka.features.module.impl.render.Animations;
import zelesta.topka.features.module.impl.render.CrossHair;
import zelesta.topka.features.module.impl.render.Removals;
import zelesta.topka.features.module.impl.utils.Panic;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.manager.event_impl.OverlayDisplayEvent;
import zelesta.topka.other.screen.clickgui.ClickGuiScreen;
import zelesta.topka.other.theme.ThemeInfectAnimation;
import zelesta.topka.other.utils.render.Render2D;

@Environment(EnvType.CLIENT)
@Mixin({InGameHud.class})
public abstract class InGameHudMixin {
    @Unique
    private boolean zelesta$shiftedHeldItemTooltip;

    @Inject(
        method = {"render"},
        at = {@At("HEAD")}
    )
    public void zelesta$renderWorldLayer(DrawContext drawContext, RenderTickCounter renderTickCounter, CallbackInfo ci) {
        if (this.zelesta$shouldRender()) {
            drawContext.createNewRootLayer();
            Render2D.beginOverlay();
            drawContext.getMatrices().pushMatrix();
            new DisplayEvent(drawContext, renderTickCounter.getTickProgress(false)).hook();
            Client.get().render2D().flushAll();
            drawContext.getMatrices().popMatrix();
            Render2D.endOverlay();
            drawContext.createNewRootLayer();
        }
    }

    @Unique
    private boolean zelesta$shouldRender() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) {
            return false;
        } else {
            Screen currentScreen = client.currentScreen;
            return !this.isLoadingScreen(currentScreen);
        }
    }

    @Inject(
        method = {"render"},
        at = {@At("TAIL")}
    )
    public void onRender(DrawContext drawContext, RenderTickCounter renderTickCounter, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (this.zelesta$shouldRender()) {
            drawContext.createNewRootLayer();
            Render2D.beginOverlay();
            drawContext.getMatrices().pushMatrix();
            Client.get().componentManager().get(CommandListScreen.class).post(drawContext.getMatrices());
            new OverlayDisplayEvent(drawContext, renderTickCounter.getTickProgress(false)).hook();
            if (!(client.currentScreen instanceof ClickGuiScreen)) {
                ThemeInfectAnimation.render();
            }

            Client.get().render2D().flushAll();
            drawContext.getMatrices().popMatrix();
            Render2D.endOverlay();
        }
    }

    @Inject(
        method = {"renderStatusEffectOverlay"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onRenderStatusEffectOverlay(DrawContext context, RenderTickCounter renderTickCounter, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(
        method = {"renderCrosshair"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void removeVanillaCrosshair(DrawContext context, RenderTickCounter renderTickCounter, CallbackInfo ci) {
        if (MinecraftClient.getInstance().currentScreen != null) {
            ci.cancel();
        } else {
            CrossHair crossHair = CrossHair.getInstance();
            if (crossHair != null && crossHair.isEnabled()) {
                crossHair.renderCrosshair(context, renderTickCounter.getTickProgress(false));
                ci.cancel();
            }
        }
    }

    @Inject(
        method = {"renderVignetteOverlay"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onRenderVignetteOverlay(DrawContext context, Entity entity, CallbackInfo ci) {
        if (Removals.hides("Vignette")) {
            ci.cancel();
        }
    }

    @Unique
    private boolean isLoadingScreen(Screen currentScreen) {
        if (currentScreen == null) {
            return false;
        } else {
            String simpleName = currentScreen.getClass().getSimpleName().toLowerCase();
            String name = currentScreen.getClass().getName().toLowerCase();
            if (simpleName.contains("loading")) {
                return true;
            } else if (simpleName.contains("progress")) {
                return true;
            } else if (simpleName.contains("connecting")) {
                return true;
            } else if (simpleName.contains("downloading")) {
                return true;
            } else if (simpleName.contains("terrain")) {
                return true;
            } else if (simpleName.contains("generating")) {
                return true;
            } else if (simpleName.contains("saving")) {
                return true;
            } else if (simpleName.contains("reload")) {
                return true;
            } else if (simpleName.contains("resource")) {
                return true;
            } else {
                return simpleName.contains("pack") ? true : name.contains("mojang");
            }
        }
    }

    @Inject(
        method = {"renderNauseaOverlay"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onRenderNauseaOverlay(DrawContext context, float var2, CallbackInfo ci) {
        if (Removals.hides("Nausea")) {
            ci.cancel();
        }
    }

    @Inject(
        method = {"renderPortalOverlay"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onRenderPortalOverlay(DrawContext context, float var2, CallbackInfo ci) {
        if (Removals.hides("Portal overlay")) {
            ci.cancel();
        }
    }

    @Inject(
        method = {"renderScoreboardSidebar"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onRenderScoreboard(DrawContext context, RenderTickCounter renderTickCounter, CallbackInfo ci) {
        if (!Panic.isPanicActive()) {
            if (Removals.hides("Scoreboard")) {
                ci.cancel();
            } else {
                HudModule hudModule = HudModules.byId("scoreboard");
                if (hudModule != null && hudModule.isEnabled()) {
                    ci.cancel();
                }
            }
        }
    }

    @Inject(
        method = {"renderStatusBars"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$cancelVanillaStatusBars(DrawContext context, CallbackInfo ci) {
        if (zelesta$hasCustomHotbar()) {
            ci.cancel();
        }
    }

    @Inject(
        method = {"shouldShowExperienceBar"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$cancelExperienceBar(CallbackInfoReturnable<Boolean> cir) {
        if (zelesta$hideVanillaExperienceBar()) {
            cir.setReturnValue(false);
        }
    }

    @WrapWithCondition(
        method = {"renderMainHud"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/hud/bar/Bar;renderBar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V"
        )},
        require = 1
    )
    private boolean zelesta$skipVanillaExperienceBar(Bar bar, DrawContext context, RenderTickCounter renderTickCounter) {
        return !zelesta$hiddenBar(bar);
    }

    @WrapWithCondition(
        method = {"renderMainHud"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/hud/bar/Bar;renderAddons(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V"
        )},
        require = 1
    )
    private boolean zelesta$skipVanillaBarAddons(Bar bar, DrawContext context, RenderTickCounter renderTickCounter) {
        return !zelesta$hiddenBar(bar);
    }

    @WrapWithCondition(
        method = {"renderMainHud"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/hud/bar/Bar;drawExperienceLevel(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/font/TextRenderer;I)V"
        )},
        require = 1
    )
    private boolean zelesta$skipVanillaExperienceLevel(DrawContext context, TextRenderer textRenderer, int var3) {
        return !zelesta$hideVanillaExperienceBar();
    }

    @Unique
    private static boolean zelesta$hiddenBar(Bar bar) {
        return bar instanceof ExperienceBar && zelesta$hideVanillaExperienceBar() || bar instanceof LocatorBar && zelesta$hasCustomHotbar();
    }

    @Unique
    private static boolean zelesta$hideVanillaExperienceBar() {
        return zelesta$hasCustomHotbar() || Removals.hides("Experience bar");
    }

    @Unique
    private static boolean zelesta$hasCustomHotbar() {
        return Panic.isPanicActive()
            ? false
            : HudModules.hotbar() != null && HudModules.hotbar().isEnabled() || HudModules.glassHotbar() != null && HudModules.glassHotbar().isEnabled();
    }

    @Inject(
        method = {"renderBossBarHud"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onRenderBossBar(DrawContext context, RenderTickCounter renderTickCounter, CallbackInfo ci) {
        if (Removals.hides("Bossbar")) {
            ci.cancel();
        }
    }

    @ModifyExpressionValue(
        method = {"renderCrosshair", "renderHotbar"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/option/SimpleOption;getValue()Ljava/lang/Object;",
            ordinal = 0,
            slice = "attackIndicator"
        )},
        slice = {@Slice(
            id = "attackIndicator",
            from = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/option/GameOptions;getAttackIndicator()Lnet/minecraft/client/option/SimpleOption;"
            )
        )},
        require = 2
    )
    private Object zelesta$hideAttackIndicator(Object object) {
        return object instanceof AttackIndicator && Removals.hides("Attack indicator") ? AttackIndicator.OFF : object;
    }

    @Inject(
        method = {"renderPlayerList"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 0
    )
    private void zelesta$renderPlayerList(DrawContext context, RenderTickCounter renderTickCounter, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        Animations animations = Client.get() != null ? Client.get().moduleManager().get(Animations.class) : null;
        if (animations != null && animations.isEnabled() && animations.tab.getValue()) {
            if (!client.options.playerListKey.isPressed() && !(animations.tab() > 0.001F)) {
                client.inGameHud.getPlayerListHud().setVisible(false);
            } else {
                client.inGameHud.getPlayerListHud().setVisible(true);
                context.createNewRootLayer();
                if (client.world != null) {
                    Scoreboard scoreboard = client.world.getScoreboard();
                    ScoreboardObjective objectiveForSlot = scoreboard.getObjectiveForSlot(ScoreboardDisplaySlot.LIST);
                    client.inGameHud.getPlayerListHud().render(context, context.getScaledWindowWidth(), scoreboard, objectiveForSlot);
                }
            }

            ci.cancel();
        }
    }

    @Inject(
        method = {"renderMainHud"},
        at = {@At("HEAD")},
        require = 0
    )
    private void zelesta$hotbarHead(DrawContext context, RenderTickCounter renderTickCounter, CallbackInfo ci) {
        Animations animations = Client.get() != null ? Client.get().moduleManager().get(Animations.class) : null;
        if (animations != null && animations.isEnabled() && animations.hotbar.getValue()) {
            context.getMatrices().pushMatrix();
            context.getMatrices().translate(0.0F, -16.0F * animations.chat());
        }
    }

    @Inject(
        method = {"renderMainHud"},
        at = {@At("RETURN")},
        require = 0
    )
    private void zelesta$hotbarReturn(DrawContext context, RenderTickCounter renderTickCounter, CallbackInfo ci) {
        Animations animations = Client.get() != null ? Client.get().moduleManager().get(Animations.class) : null;
        if (animations != null && animations.isEnabled() && animations.hotbar.getValue()) {
            context.getMatrices().popMatrix();
        }
    }

    @ModifyArg(
        method = {"renderHotbar"},
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIII)V",
            ordinal = 1
        ),
        index = 2,
        require = 0
    )
    private int zelesta$hotbarSelectionSlot(int var1) {
        MinecraftClient client = MinecraftClient.getInstance();
        Animations animations = Client.get() != null ? Client.get().moduleManager().get(Animations.class) : null;
        if (animations != null && animations.isEnabled() && animations.slot.getValue() && client.player != null) {
            int selectedSlot = client.player.getInventory().getSelectedSlot();
            return Math.round((float)(var1 - selectedSlot * 20) + animations.slot() * 20.0F);
        } else {
            return var1;
        }
    }

    @Inject(
        method = {"renderHeldItemTooltip"},
        at = {@At("HEAD")},
        require = 0
    )
    private void zelesta$heldItemTooltipHead(DrawContext context, CallbackInfo ci) {
        this.zelesta$shiftedHeldItemTooltip = zelesta$hasCustomHotbar();
        if (this.zelesta$shiftedHeldItemTooltip) {
            context.getMatrices().pushMatrix();
            context.getMatrices().translate(0.0F, -24.0F);
        }
    }

    @Inject(
        method = {"renderHeldItemTooltip"},
        at = {@At("RETURN")},
        require = 0
    )
    private void zelesta$heldItemTooltipReturn(DrawContext context, CallbackInfo ci) {
        if (this.zelesta$shiftedHeldItemTooltip) {
            context.getMatrices().popMatrix();
            this.zelesta$shiftedHeldItemTooltip = false;
        }
    }
}
